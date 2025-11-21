const functions = require("firebase-functions");
const axios = require("axios");
const generatePassword = require("./generatePassword"); // import helper

// Sandbox credentials
const SHORTCODE = "174379";
const CONSUMER_KEY = "NGzTSGoTAg9VGA5N2EQwtkSSqkBJ8EvNz4sWA1EP3BiuyAHM";
const CONSUMER_SECRET = "WuB3OaSqva1DHP2ZIPCzY6QnvK8o37rAJfH4WpNxnOMlD3tCXXbOZPP3AG4cSShF";
const PASSKEY = "TI8y3Onqk0QbPQXEh8CGFPZdFoaKSLJRT1FyKLeXw9WBuy0EMxHbssN3wOd5oHvmEkHdctn2IFXUSAPrrxTLxGk6WXyEROcA+3kURCKXe+2TvU1Nqqv58oQnV97PzFOwbi/HtbAzFBtGQzymSPK5LbK1MEiRpxMsLW18RbpehcaCwN48FsR89KGhw4K+lklwSHWHUFKgcfMmFvegDw0CI0cFr4eKePlqKvmzuR1eQ5mSSnlGj8nZMm8AijHqkH48mYMiyLN/axm90/4iL021VpXhz6GfzY7A5DUkWPkGXv/nQSkP+AXkNVgLbUgxPv36E5/4XwfCs7zKtjGwPjaAQQ==";
const CALLBACK_URL = "https://example.com/callback"; // sandbox dummy URL

// Generate OAuth token
async function getAccessToken() {
    const auth = Buffer.from(`${CONSUMER_KEY}:${CONSUMER_SECRET}`).toString("base64");
    const url = "https://sandbox.safaricom.co.ke/oauth/v1/generate?grant_type=client_credentials";
    const response = await axios.get(url, { headers: { Authorization: `Basic ${auth}` } });
    return response.data.access_token;
}

// STK Push cloud function
exports.lipaNaMpesaOnline = functions.https.onRequest(async (req, res) => {
    try {
        const { phone, amount } = req.body;

        if (!phone || !amount) {
            return res.status(400).send({ error: "Phone and amount are required" });
        }

        const token = await getAccessToken();
        const { password, timestamp } = generatePassword(SHORTCODE, PASSKEY);

        const stkResponse = await axios.post(
            "https://sandbox.safaricom.co.ke/mpesa/stkpush/v1/processrequest",
            {
                BusinessShortCode: SHORTCODE,
                Password: password,
                Timestamp: timestamp,
                TransactionType: "CustomerPayBillOnline",
                Amount: amount,
                PartyA: phone,
                PartyB: SHORTCODE,
                PhoneNumber: phone,
                CallBackURL: CALLBACK_URL,
                AccountReference: "Test123",
                TransactionDesc: "Payment Test",
            },
            { headers: { Authorization: `Bearer ${token}` } }
        );

        res.status(200).send(stkResponse.data);
    } catch (error) {
        console.error(error.response?.data || error.message);
        res.status(500).send(error.response?.data || error.message);
    }
});
