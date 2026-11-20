// 用 Playwright 直接打开部署后的应用：截图 + 控制台错误 + 文本摘要
const path = require("path");
const { chromium } = require("C:/Users/wuyan/AppData/Roaming/npm/node_modules/@playwright/cli/node_modules/playwright-core");

const URL = process.argv[2] || "http://123.57.144.41/";
const OUT = process.argv[3] || path.join(__dirname, "shot.png");
const PROXY = process.env.PW_PROXY || "";

(async () => {
  const launchOpts = {
    headless: false,
    executablePath: process.env.PW_CHROME || "C:/Program Files/Google/Chrome/Application/chrome.exe",
    args: ["--no-proxy-server", "--window-position=0,0"],
  };
  if (PROXY) {
    launchOpts.args = ["--window-position=0,0"];
    launchOpts.proxy = { server: PROXY };
  }
  const browser = await chromium.launch(launchOpts);
  const page = await browser.newPage();
  const errors = [];
  page.on("console", (m) => { if (m.type() === "error") errors.push(m.text()); });
  page.on("pageerror", (e) => errors.push("pageerror: " + e.message));
  page.on("requestfailed", (r) => errors.push("requestfailed: " + r.url() + " " + (r.failure() || {}).errorText));
  let status = null;
  try {
    const resp = await page.goto(URL, { waitUntil: "domcontentloaded", timeout: 30000 });
    status = resp ? resp.status() : null;
  } catch (e) {
    console.log("NAV_ERROR=" + e.message);
  }
  await page.waitForTimeout(1500);
  const title = await page.title().catch(() => "");
  const text = (await page.evaluate(() => document.body ? document.body.innerText : "")).slice(0, 1500);
  await page.screenshot({ path: OUT, fullPage: true }).catch((e) => console.log("SHOT_ERR=" + e.message));
  console.log("URL=" + page.url());
  console.log("STATUS=" + status);
  console.log("TITLE=" + title);
  console.log("CONSOLE_ERRORS=" + JSON.stringify(errors));
  console.log("TEXT_START");
  console.log(text);
  console.log("TEXT_END");
  console.log("SHOT=" + OUT);
  await browser.close();
})().catch((e) => { console.log("FATAL=" + e.stack); process.exit(1); });