const base64 = require("base-64");

/**
 * Generates the STK push password for M-Pesa
 * @param {string} shortcode - The business short code
 * @param {string} passkey - The M-Pesa passkey
 * @return {object} - { password, timestamp }
 */
function generatePassword(shortcode, passkey) {
  // Kenya time UTC+3
  const now = new Date(new Date().getTime() + 3 * 60 * 60 * 1000);

  const timestamp =
        now.getFullYear().toString() +
        String(now.getMonth() + 1).padStart(2, "0") +
        String(now.getDate()).padStart(2, "0") +
        String(now.getHours()).padStart(2, "0") +
        String(now.getMinutes()).padStart(2, "0") +
        String(now.getSeconds()).padStart(2, "0");

  const password = base64.encode(shortcode + passkey + timestamp);

  return {password, timestamp};
}

// For testing standalone
if (require.main === module) {
  const SHORTCODE = "174379";
  const PASSKEY = "TI8y3Onqk0QbPQXEh8CGFPZdFoaKSLJRT1FyKLeXw9WBuy0EMxHbssN3wOd5oHvmEkHdctn2IFXUSAPrrxTLxGk6WXyEROcA+3kURCKXe+2TvU1Nqqv58oQnV97PzFOwbi/HtbAz" + 
  "FBtGQzymSPK5LbK1MEiRpxMsLW18RbpehcaCwN48FsR89KGhw4K+lklwSHWHUFKgcfMmFvegDw0CI0cFr4eKePlqKvmzuR1eQ5mSSnlGj8nZMm8AijHqkH48mYMiyLN/axm90/4iL021VpXhz6GfzY7A5DUkWPkGXv/nQSkP+AXkNVgLbUgxPv36E5/4XwfCs7zKtjGwPjaAQQ==";

  const result = generatePassword(SHORTCODE, PASSKEY);
  console.log("Password:", result.password);
  console.log("Timestamp:", result.timestamp);
}

module.exports = generatePassword;
