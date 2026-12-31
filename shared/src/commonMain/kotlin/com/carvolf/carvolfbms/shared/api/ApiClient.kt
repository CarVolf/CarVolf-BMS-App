package com.carvolf.carvolfbms.shared.api

import com.carvolf.carvolfbms.shared.auth.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.timeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * How /api/v1 JSON is read and written. One instance: tests decode with it too, so they see what the client sees.
 * Unknown keys are ignored (the server can add fields first) and nulls are left out of request bodies.
 */
internal val ApiJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

/**
 * The /api/v1 client. Every call sends the bearer token and the chosen garage and branch
 * (X-CarVolf-Garage / X-CarVolf-Branch); the server checks each against the person's memberships.
 * A 401 clears the stored session, which sends the app back to sign-in.
 */
class ApiClient(
    private val config: ApiConfig,
    private val session: SessionStore,
    engine: HttpClientEngine? = null,
) {
    val json: Json = ApiJson

    private val http: HttpClient = HttpClient(engine ?: apiEngine()) { setUp() }

    private fun HttpClientConfig<*>.setUp() {
        expectSuccess = false
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            // Without this OkHttp keeps its own 10 s read timeout, which cuts off a sign-in while the server wakes
            // from idle (cold function plus a suspended database) long before the 30 s request budget.
            socketTimeoutMillis = 30_000
            requestTimeoutMillis = 30_000
        }
        defaultRequest {
            url(config.baseUrl.trimEnd('/') + "/")
            header(HttpHeaders.UserAgent, config.userAgent)
            if (config.vercelBypass.isNotBlank()) header("x-vercel-protection-bypass", config.vercelBypass)
        }
    }

    suspend fun signIn(email: String, password: String): SignInResponse =
        call(SignInResponse.serializer(), authenticated = false) {
            http.post("api/v1/auth/sign-in") {
                contentType(ContentType.Application.Json)
                setBody(SignInRequest(email, password))
            }
        }

    suspend fun signOut() {
        call(kotlinx.serialization.json.JsonElement.serializer(), authenticated = true) {
            http.post("api/v1/auth/sign-out") { withSession() }
        }
    }

    suspend fun me(): Me = call(Me.serializer(), authenticated = true) {
        http.get("api/v1/me") { withSession() }
    }

    /** Open job cards at the chosen branch. [tab]: in_progress, awaiting_parts, awaiting_qc or all. */
    suspend fun jobCards(tab: String = "all", assignedToMe: Boolean = false, page: Int = 1, size: Int = 50): JobCardPage =
        call(JobCardPage.serializer(), authenticated = true) {
            http.get("api/v1/job-cards") {
                withSession()
                parameter("tab", tab)
                if (assignedToMe) parameter("assigned", "me")
                parameter("page", page)
                parameter("size", size)
            }
        }

    suspend fun jobCard(id: String): JobCardDetail = call(JobCardDetail.serializer(), authenticated = true) {
        http.get("api/v1/job-cards/$id") { withSession() }
    }

    /** One workflow step: start, pause, resume or complete. Returns the server's confirmation. */
    suspend fun jobCardStep(id: String, step: JobCardStep): String? = message(authenticated = true) {
        http.post("api/v1/job-cards/$id/${step.path}") { withSession() }
    }

    /** Sets a requested-service task to pending, in_progress, done or skipped. */
    suspend fun updateTask(id: String, taskId: String, status: String): String? = message(authenticated = true) {
        http.patch("api/v1/job-cards/$id/tasks/$taskId") {
            withSession()
            contentType(ContentType.Application.Json)
            setBody(TaskStatusBody(status))
        }
    }

    /** Sets the job card's engineer, or nobody with "". The bay and expected delivery stay as they are. */
    suspend fun assignEngineer(id: String, staffId: String): String? = message(authenticated = true) {
        http.put("api/v1/job-cards/$id/engineer") { jsonBody(EngineerBody(staffId)) }
    }

    /** The garage's active staff, for Assign Engineer (job_sheets, edit). */
    suspend fun engineerOptions(): EngineerOptions = call(EngineerOptions.serializer(), authenticated = true) {
        http.get("api/v1/options/job-card-engineers") { withSession() }
    }

    // ---------- Job card lines, requests and inspection points ----------
    // Each change is a creating or removing request: never retried here (a retry could add a line and reserve
    // stock twice). After a network error the screen reloads the job card before the person tries again.

    /** Adds a requested-service task (and a Work Requested line). Open job cards only. */
    suspend fun addRequest(id: String, text: String): String? = message(authenticated = true) {
        http.post("api/v1/job-cards/$id/requests") { jsonBody(RequestBody(text)) }
    }

    /** Adds one service, part, labour or other-charge line. An inventory part reserves stock. */
    suspend fun addLine(id: String, line: AddLineBody): String? = message(authenticated = true) {
        http.post("api/v1/job-cards/$id/lines") { jsonBody(line) }
    }

    /** Removes a line; a reserved part goes back to stock. */
    suspend fun removeLine(id: String, lineId: String): String? = message(authenticated = true) {
        http.delete("api/v1/job-cards/$id/lines/$lineId") { withSession() }
    }

    /** Adds an inspection point, with an optional photo, as multipart form data. Returns the server's confirmation. */
    suspend fun addInspectionPoint(id: String, title: String, result: String, note: String, photo: PhotoUpload?): String? =
        message(authenticated = true) {
            http.submitFormWithBinaryData(
                "api/v1/job-cards/$id/inspection-points",
                formData {
                    append("title", title.trim())
                    append("result", result)
                    append("note", note.trim())
                    // The filename is what makes the server read this part as a file, not text.
                    if (photo != null) append(
                        "photo",
                        photo.bytes,
                        Headers.build {
                            append(HttpHeaders.ContentType, photo.contentType)
                            append(HttpHeaders.ContentDisposition, "filename=\"${photo.fileName}\"")
                        },
                    )
                },
            ) {
                withSession()
                // A photo on a slow workshop connection needs longer than a JSON call.
                timeout { requestTimeoutMillis = 90_000; socketTimeoutMillis = 90_000 }
            }
        }

    /** Removes an inspection point and its photo. */
    suspend fun removeInspectionPoint(id: String, pointId: String): String? = message(authenticated = true) {
        http.delete("api/v1/job-cards/$id/inspection-points/$pointId") { withSession() }
    }

    /**
     * The line picker for an existing job card: its branch's catalogue, for its car (job_sheets, edit).
     * [allParts] (Show All Parts) asks for every part, each still marked with whether it fits.
     */
    suspend fun jobCardLineOptions(jobCardId: String, allParts: Boolean = false): JobCardLineOptions =
        lineOptions("jobCardId", jobCardId, allParts)

    /** The line picker for Create Job Card: the chosen branch's catalogue, for this vehicle (job_sheets, create). */
    suspend fun createJobCardLineOptions(vehicleId: String, allParts: Boolean = false): JobCardLineOptions =
        lineOptions("vehicleId", vehicleId, allParts)

    private suspend fun lineOptions(key: String, id: String, allParts: Boolean): JobCardLineOptions =
        call(JobCardLineOptions.serializer(), authenticated = true) {
            http.get("api/v1/options/job-card-lines") {
                withSession()
                parameter(key, id)
                if (allParts) parameter("all", "1")
            }
        }

    /** Vehicles at Ready for Delivery at the chosen branch (delivery, view). */
    suspend fun deliveries(tab: DeliveryTab = DeliveryTab.GatePassIssued, page: Int = 1, size: Int = 50): DeliveryPage =
        call(DeliveryPage.serializer(), authenticated = true) {
            http.get("api/v1/deliveries") {
                withSession()
                parameter("tab", tab.key)
                parameter("page", page)
                parameter("size", size)
            }
        }

    /** The pass a scanned QR points at (delivery, edit). The token goes in the body, never the URL. */
    suspend fun gatePassByToken(token: String): GatePassLookup = call(GatePassLookup.serializer(), authenticated = true) {
        http.post("api/v1/gate-passes/lookup") {
            withSession()
            contentType(ContentType.Application.Json)
            setBody(TokenBody(token))
        }
    }

    /** The pass with this printed number, for release by OTP (delivery, edit). */
    suspend fun gatePassByNumber(number: String): GatePassLookup = call(GatePassLookup.serializer(), authenticated = true) {
        http.post("api/v1/gate-passes/lookup") {
            withSession()
            contentType(ContentType.Application.Json)
            setBody(NumberBody(GatePassQr.normaliseNumber(number)))
        }
    }

    /** Releases the vehicle on the scanned QR. A refusal is an outcome, not an exception. */
    suspend fun verifyGateScan(token: String): GateOutcome = call(GateOutcome.serializer(), authenticated = true) {
        http.post("api/v1/gate-passes/verify-scan") {
            withSession()
            contentType(ContentType.Application.Json)
            setBody(TokenBody(token))
        }
    }

    /** Releases the vehicle on the receiver's 6-digit OTP. A wrong OTP is an outcome with attemptsLeft. */
    suspend fun verifyGateOtp(gatePassId: String, otp: String): GateOutcome = call(GateOutcome.serializer(), authenticated = true) {
        http.post("api/v1/gate-passes/$gatePassId/verify-otp") {
            withSession()
            contentType(ContentType.Application.Json)
            setBody(OtpBody(otp))
        }
    }

    // ---------- Create Job Card ----------

    /** What Create Job Card offers (job_sheets, create). */
    suspend fun jobCardFormOptions(): JobCardFormOptions = call(JobCardFormOptions.serializer(), authenticated = true) {
        http.get("api/v1/options/job-card") { withSession() }
    }

    /** Vehicles by registration, owner mobile or owner name. The text goes in the body, never the URL. */
    suspend fun searchVehicles(query: String): List<VehicleOption> =
        call(ListSerializer(VehicleOption.serializer()), authenticated = true) {
            http.post("api/v1/check-ins/vehicle-search") { jsonBody(SearchBody(query)) }
        }

    /** Customers by mobile number or name (vehicles/view), for Create Job Card's Different Customer. In the body, never the URL. */
    suspend fun searchOwners(query: String): List<OwnerOption> =
        call(ListSerializer(OwnerOption.serializer()), authenticated = true) {
            http.post("api/v1/vehicles/owner-search") { jsonBody(SearchBody(query)) }
        }

    /** Opens the visit and its job card. A vehicle with an open job comes back as [CreatedJobCard.openJob], creating nothing. */
    suspend fun createJobCard(body: CreateJobCardBody): Saved<CreatedJobCard> = saved(CreatedJobCard.serializer()) {
        http.post("api/v1/job-cards") { jsonBody(body) }
    }

    /** Register Vehicle's vehicle master and locations (vehicles/view). */
    suspend fun customerVehicleOptions(): CustomerVehicleOptions = call(CustomerVehicleOptions.serializer(), authenticated = true) {
        http.get("api/v1/options/customer-vehicle") { withSession() }
    }

    /** Registers a vehicle, with a new customer when [CustomerVehicleBody.customer] is set. A used mobile or a known registration comes back instead, creating nothing. */
    suspend fun registerVehicle(body: CustomerVehicleBody): Saved<RegisteredVehicle> = saved(RegisteredVehicle.serializer()) {
        http.post("api/v1/customer-vehicles") { jsonBody(body) }
    }

    // ---------- Create Estimate ----------

    /** Open visits at the chosen branch to quote for (estimates, create). */
    suspend fun estimateJobs(): List<EstimateJob> = call(ListSerializer(EstimateJob.serializer()), authenticated = true) {
        http.get("api/v1/estimates/open-jobs") { withSession() }
    }

    suspend fun estimateFormOptions(jobId: String): EstimateFormOptions = call(EstimateFormOptions.serializer(), authenticated = true) {
        http.get("api/v1/options/estimate") {
            withSession()
            parameter("jobId", jobId)
        }
    }

    suspend fun createEstimate(body: CreateEstimateBody): Saved<SavedEstimate> = saved(SavedEstimate.serializer()) {
        http.post("api/v1/estimates") { jsonBody(body) }
    }

    // ---------- Create Counter Sale ----------

    suspend fun invoiceFormOptions(): InvoiceFormOptions = call(InvoiceFormOptions.serializer(), authenticated = true) {
        http.get("api/v1/options/invoice") { withSession() }
    }

    /** Customers by name, mobile or code. The text goes in the body, never the URL. */
    suspend fun searchBillingCustomers(query: String): List<CustomerOption> =
        call(ListSerializer(CustomerOption.serializer()), authenticated = true) {
            http.post("api/v1/invoices/customer-search") { jsonBody(SearchBody(query)) }
        }

    suspend fun billingCustomer(id: String): BillingCustomer = call(BillingCustomer.serializer(), authenticated = true) {
        http.get("api/v1/invoices/customers/$id") { withSession() }
    }

    suspend fun createInvoice(body: CreateInvoiceBody): Saved<SavedInvoice> = saved(SavedInvoice.serializer()) {
        http.post("api/v1/invoices") { jsonBody(body) }
    }

    private inline fun <reified B> HttpRequestBuilder.jsonBody(body: B) {
        withSession()
        contentType(ContentType.Application.Json)
        setBody(body)
    }

    /** A create or edit: the record and the server's message. Never retried here, so a slow answer can't make a second record. */
    private suspend fun <T> saved(serializer: KSerializer<T>, request: suspend () -> HttpResponse): Saved<T> =
        decode(authenticated = true, request) { text, _ ->
            val envelope = json.decodeFromString(Envelope.serializer(serializer), text)
            Saved(envelope.data, envelope.message)
        }

    private fun HttpRequestBuilder.withSession() {
        session.token()?.let { bearerAuth(it) }
        session.garageId()?.let { header(GARAGE_HEADER, it) }
        session.branchId()?.let { header(BRANCH_HEADER, it) }
    }

    suspend fun overview(period: OverviewPeriod = OverviewPeriod.Month): Overview = call(Overview.serializer(), authenticated = true) {
        http.get("api/v1/overview") {
            withSession()
            parameter("period", period.key)
        }
    }

    suspend fun payments(period: PaymentsPeriod = PaymentsPeriod.Month): PaymentsOverview = call(PaymentsOverview.serializer(), authenticated = true) {
        http.get("api/v1/payments") {
            withSession()
            parameter("period", period.key)
        }
    }

    /**
     * The Vehicles list, garage-wide, newest first. With [query] it searches (registration, make and model, owner
     * name or mobile) through POST /api/v1/vehicles/search, so the text never goes in a URL.
     */
    suspend fun vehicles(query: String = "", status: VehicleStatusFilter? = null, page: Int = 1, size: Int = 25): VehiclePage =
        call(VehiclePage.serializer(), authenticated = true) {
            val q = query.trim()
            if (q.isEmpty()) {
                http.get("api/v1/vehicles") {
                    withSession()
                    status?.let { parameter("status", it.key) }
                    parameter("page", page)
                    parameter("size", size)
                }
            } else {
                http.post("api/v1/vehicles/search") { jsonBody(VehicleSearchBody(q, status?.key, page, size)) }
            }
        }

    /** The Staff list (staff/view), by name. With [query] it searches in a POST body, so names and phones stay out of URLs. */
    suspend fun staff(query: String = "", status: StaffStatusFilter? = null, page: Int = 1, size: Int = 50): StaffPage =
        call(StaffPage.serializer(), authenticated = true) {
            val q = query.trim()
            if (q.isEmpty()) {
                http.get("api/v1/staff") {
                    withSession()
                    status?.let { parameter("status", it.key) }
                    parameter("page", page)
                    parameter("size", size)
                }
            } else {
                http.post("api/v1/staff/search") { jsonBody(StaffSearchBody(q, status?.key, page, size)) }
            }
        }

    /** The signed-in person's own attendance: [month] as "YYYY-MM", or this month. */
    suspend fun myAttendance(month: String? = null): MyAttendance = call(MyAttendance.serializer(), authenticated = true) {
        http.get("api/v1/attendance/me") {
            withSession()
            month?.let { parameter("month", it) }
        }
    }

    /** Checks the signed-in person in for today. A wrong [code] or a [place] too far away is a field error: code or location. */
    suspend fun checkIn(code: String?, place: Place?): String? = message(authenticated = true) {
        http.post("api/v1/attendance/check-in") { jsonBody(SelfCheckBody(code, place?.latitude, place?.longitude)) }
    }

    /** Checks the signed-in person out for today, as [checkIn]. */
    suspend fun checkOut(code: String?, place: Place?): String? = message(authenticated = true) {
        http.post("api/v1/attendance/check-out") { jsonBody(SelfCheckBody(code, place?.latitude, place?.longitude)) }
    }

    /** The vehicle page; another garage's vehicle is a not-found error. */
    suspend fun vehicle(id: String): VehicleDetail = call(VehicleDetail.serializer(), authenticated = true) {
        http.get("api/v1/vehicles/$id") { withSession() }
    }

    /** Edits a vehicle (vehicles/edit). [changes] holds only the changed fields, by the server's names; "" clears one. */
    suspend fun updateVehicle(id: String, changes: Map<String, String>): Saved<UpdatedVehicle> = saved(UpdatedVehicle.serializer()) {
        http.patch("api/v1/vehicles/$id") { jsonBody(changes) }
    }

    /** No search: names and plates stay out of the URL, as the server asks. */
    suspend fun outstanding(age: AgeBucket? = null, page: Int = 1, size: Int = 50): OutstandingPage =
        call(OutstandingPage.serializer(), authenticated = true) {
            http.get("api/v1/payments/outstanding") {
                withSession()
                age?.let { parameter("age", it.key) }
                parameter("page", page)
                parameter("size", size)
            }
        }

    /** Adds a part (inventory, create); any opening stock goes to the chosen branch. */
    suspend fun createPart(body: CreatePartBody): Saved<CreatedPart> = saved(CreatedPart.serializer()) {
        http.post("api/v1/parts") { jsonBody(body) }
    }

    suspend fun parts(query: String? = null, stock: StockFilter? = null, category: String? = null, page: Int = 1, size: Int = 50): PartsPage =
        call(PartsPage.serializer(), authenticated = true) {
            http.get("api/v1/parts") {
                withSession()
                query?.trim()?.takeIf { it.isNotEmpty() }?.let { parameter("q", it) }
                stock?.let { parameter("stock", it.key) }
                category?.let { parameter("category", it) }
                parameter("page", page)
                parameter("size", size)
            }
        }

    // ---------- Settings → Services ----------

    /** The garage's own services, on and off (settings, view, while Services is on for the garage; 403 otherwise). */
    suspend fun garageServices(): GarageServices = call(GarageServices.serializer(), authenticated = true) {
        http.get("api/v1/services") { withSession() }
    }

    suspend fun serviceFormOptions(): ServiceFormOptions = call(ServiceFormOptions.serializer(), authenticated = true) {
        http.get("api/v1/options/service") { withSession() }
    }

    /** Adds a service, or with [id] saves that one's whole form. */
    suspend fun saveService(id: String?, body: ServiceBody): Saved<SavedService> = saved(SavedService.serializer()) {
        if (id == null) http.post("api/v1/services") { jsonBody(body) } else http.put("api/v1/services/$id") { jsonBody(body) }
    }

    /** Off keeps the service in the list and out of every picker. */
    suspend fun setServiceActive(id: String, active: Boolean): String? = message(authenticated = true) {
        http.post("api/v1/services/$id/status") { jsonBody(ServiceStatusBody(active)) }
    }

    /** One that documents use is archived instead; the server's message says so. */
    suspend fun deleteService(id: String): String? = message(authenticated = true) {
        http.delete("api/v1/services/$id") { withSession() }
    }

    suspend fun renameServiceCategory(from: String, to: String): String? = message(authenticated = true) {
        http.post("api/v1/services/categories/rename") { jsonBody(RenameServiceCategoryBody(from, to)) }
    }

    /** Its services stay, under Other Services. */
    suspend fun deleteServiceCategory(name: String): String? = message(authenticated = true) {
        http.post("api/v1/services/categories/delete") { jsonBody(ServiceCategoryBody(name)) }
    }

    private suspend fun <T> call(
        serializer: KSerializer<T>,
        authenticated: Boolean,
        request: suspend () -> HttpResponse,
    ): T = decode(authenticated, request) { text, status ->
        json.decodeFromString(Envelope.serializer(serializer), text).data
    }

    /** For steps whose answer is { data: null, message }: returns the message. */
    private suspend fun message(authenticated: Boolean, request: suspend () -> HttpResponse): String? =
        decode(authenticated, request) { text, _ ->
            json.decodeFromString(Envelope.serializer(kotlinx.serialization.json.JsonElement.serializer()), text).message
        }

    private suspend fun <T> decode(
        authenticated: Boolean,
        request: suspend () -> HttpResponse,
        read: (text: String, status: Int) -> T,
    ): T {
        val response = try {
            request()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // The cause goes to the log (logcat on Android) so a failure that never reaches the server can be
            // told apart: DNS, TLS, timeout, or a bug building the request. It names no body, so no password.
            println("CarVolf API: request failed before an answer: $e")
            throw ApiException(0, ApiException.NETWORK, "Can't reach CarVolf. Check the connection and try again.", cause = e)
        }
        val text = response.bodyAsText()
        if (response.status.isSuccess()) {
            return try {
                read(text, response.status.value)
            } catch (e: SerializationException) {
                throw ApiException(response.status.value, ApiException.UNEXPECTED, "The server sent an answer the app can't read. Update the app.")
            }
        }
        val error = try {
            json.decodeFromString(ErrorEnvelope.serializer(), text).error
        } catch (e: SerializationException) {
            null
        }
        if (authenticated && response.status.value == 401) session.clear()
        throw ApiException(
            status = response.status.value,
            code = error?.code ?: ApiException.UNEXPECTED,
            message = error?.message ?: "The server answered ${response.status.value}. Try again in a minute.",
            fieldErrors = error?.fieldErrors ?: emptyMap(),
        )
    }

    companion object {
        const val GARAGE_HEADER = "X-CarVolf-Garage"
        const val BRANCH_HEADER = "X-CarVolf-Branch"
    }
}

enum class JobCardStep(val path: String) { Start("start"), Pause("pause"), Resume("resume"), Complete("complete") }
