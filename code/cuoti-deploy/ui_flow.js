// 真实浏览器走一遍：登录页 → 填口令 → 主页；输出截图与错误
const path = require("path");
const { chromium } = require("C:/Users/wuyan/AppData/Roaming/npm/node_modules/@playwright/cli/node_modules/playwright-core");

const BASE = process.env.CUOTI_BASE || "http://123.57.144.41/";
const PASSCODE = process.env.CUOTI_PASSCODE || "";
const OUTDIR = process.argv[2] || __dirname;

(async () => {
  const browser = await chromium.launch({
    headless: false,
    executablePath: "C:/Program Files/Google/Chrome/Application/chrome.exe",
    args: [
      "--no-proxy-server",
      "--window-position=0,0",
      "--disable-features=HttpsUpgrades,HttpsFirstBalancedModeAutoEnable,HttpsFirstModeV2,HttpsOnlyMode",
    ],
  });
  const page = await browser.newPage();
  const errors = [];
  page.on("console", (m) => { if (m.type() === "error") errors.push(m.text()); });
  page.on("pageerror", (e) => errors.push("pageerror: " + e.message));
  page.on("requestfailed", (r) => errors.push("requestfailed: " + r.url() + " " + (r.failure() || {}).errorText));

  const resp = await page.goto(BASE, { waitUntil: "networkidle", timeout: 30000 });
  await page.screenshot({ path: path.join(OUTDIR, "01-login.png"), fullPage: false });
  console.log("STEP1_URL=" + page.url() + " STATUS=" + (resp && resp.status()));
  console.log("STEP1_TITLE=" + (await page.title()));
  const loginVisible = await page.locator("#sPass").count();
  console.log("STEP1_HAS_PASSCODE_INPUT=" + loginVisible);

  if (loginVisible && PASSCODE) {
    await page.fill("#sPass", PASSCODE);
    await page.click("#sSave");
    await page.waitForTimeout(3000);
    await page.screenshot({ path: path.join(OUTDIR, "02-main.png"), fullPage: false });
    console.log("STEP2_HAS_SETUP=" + (await page.locator("#sPass").count()));
    const body = (await page.evaluate(() => document.body.innerText)).slice(0, 800);
    console.log("STEP2_TEXT_START");
    console.log(body);
    console.log("STEP2_TEXT_END");
  }
  console.log("CONSOLE_ERRORS=" + JSON.stringify(errors));
  await browser.close();
  console.log("DONE");
})().catch((e) => { console.log("FATAL=" + e.stack); process.exit(1); });