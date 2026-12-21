const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');
const OUT = process.argv[2] || path.join(__dirname, 'shots');
const DSF = Number(process.argv[3] || 1);
const only = process.argv[4];
const B = process.env.BLUEMOON_WEB_URL || 'http://127.0.0.1:5173';
const PASSWORD = process.env.DEMO_PASSWORD;
if (!PASSWORD) { console.error('Set DEMO_PASSWORD (demo account password from .env)'); process.exit(1); }
const plan = JSON.parse(fs.readFileSync(process.env.PLAN || path.join(__dirname, 'plan.json'), 'utf8'));
fs.mkdirSync(OUT, { recursive: true });
(async () => {
  const browser = await chromium.launch();
  for (const grp of plan) {
    if (only && grp.key !== only) continue;
    const ctx = await browser.newContext({ viewport: grp.viewport, deviceScaleFactor: DSF, locale: 'vi-VN', timezoneId: 'Asia/Ho_Chi_Minh', colorScheme: 'light' });
    const page = await ctx.newPage();
    await page.goto(B + '/dang-nhap');
    await page.locator('input').first().fill(grp.user);
    await page.locator('input[type=password]').fill(PASSWORD);
    await page.locator('button[type=submit]').click();
    await page.waitForURL(u => !u.pathname.includes('dang-nhap'), { timeout: 15000 });
    for (const s of grp.screens) {
      await page.goto(B + s.path);
      await page.waitForLoadState('networkidle');
      if (process.env.FIXCSS) await page.addStyleTag({ path: process.env.FIXCSS });
      await page.waitForTimeout(700);
      if (s.actions) for (const a of s.actions) {
        try {
          if (a.click) await page.getByText(a.click, { exact: a.exact ?? false }).first().click();
          if (a.role) await page.getByRole(a.role, { name: a.name }).first().click();
          if (a.fill) await page.locator(a.fill).first().fill(a.value);
          if (a.select) await page.locator(a.select).first().selectOption({ index: a.index });
          if (a.press) await page.keyboard.press(a.press);
          await page.waitForLoadState('networkidle'); await page.waitForTimeout(a.wait || 500);
        } catch (e) { console.log('ACTION FAIL', s.name, JSON.stringify(a), e.message.split('\n')[0]); }
      }
      const file = `${OUT}/${grp.key}__${s.name}.png`;
      if (s.viewportOnly) { await page.screenshot({ path: file }); console.log(file); continue; }
      const h = await page.evaluate(() => Math.max(document.documentElement.scrollHeight, document.body.scrollHeight));
      await page.setViewportSize({ width: grp.viewport.width, height: Math.max(grp.viewport.height, h) });
      await page.waitForTimeout(400);
      const h2 = await page.evaluate(() => Math.max(document.documentElement.scrollHeight, document.body.scrollHeight));
      if (h2 > h) await page.setViewportSize({ width: grp.viewport.width, height: h2 });
      await page.screenshot({ path: file, fullPage: true });
      await page.setViewportSize(grp.viewport);
      const err = await page.locator('.error, [role=alert]').allInnerTexts().catch(() => []);
      console.log(file, err.length ? 'ALERTS: ' + err.join(' | ').slice(0, 160) : '');
    }
    await ctx.close();
  }
  await browser.close();
})();
