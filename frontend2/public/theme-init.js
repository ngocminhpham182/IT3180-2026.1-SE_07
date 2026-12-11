// Apply before styles paint, including on refresh and before React mounts.
(() => {
  let preference;
  try {
    preference = localStorage.getItem("bluemoon_theme");
  } catch {}
  const theme =
    preference === "dark" || preference === "light"
      ? preference
      : window.matchMedia("(prefers-color-scheme: dark)").matches
        ? "dark"
        : "light";
  document.documentElement.dataset.theme = theme;
  document
    .querySelector('meta[name="theme-color"]')
    ?.setAttribute("content", theme === "dark" ? "#141d24" : "#f4f7fa");
})();
