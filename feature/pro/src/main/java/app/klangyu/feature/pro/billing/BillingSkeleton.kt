package app.klangyu.feature.pro.billing

interface BillingGateway {
    suspend fun launchPurchase(): Boolean
    suspend fun restorePurchases(): Boolean
}

class NoOpBillingGateway : BillingGateway {
    override suspend fun launchPurchase(): Boolean = false
    override suspend fun restorePurchases(): Boolean = false
}
