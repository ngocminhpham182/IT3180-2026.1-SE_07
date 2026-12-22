import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");
  return {
    plugins: [react()],
    build: {
      rollupOptions: {
        output: {
          // Tách thư viện khỏi mã ứng dụng: gói chính nhỏ hơn 500 kB và
          // trình duyệt giữ được cache thư viện khi chỉ mã ứng dụng thay đổi.
          manualChunks(id) {
            if (!id.includes("node_modules")) return undefined;
            if (
              /[\\/]node_modules[\\/](react|react-dom|scheduler)[\\/]/.test(id)
            )
              return "react";
            if (
              /[\\/]node_modules[\\/](react-router|react-router-dom)[\\/]/.test(
                id,
              )
            )
              return "router";
            return "vendor";
          },
        },
      },
    },
    server: {
      host: "127.0.0.1",
      port: 5173,
      proxy: {
        "/api/v1": {
          target: env.API_PROXY_TARGET || "http://localhost:8080",
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api\/v1(?=\/|\?|$)/, ""),
        },
        "/api": {
          target: env.API_PROXY_TARGET || "http://localhost:8080",
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api(\/v1)?(?=\/|\?|$)/, ""),
        },
      },
    },
  };
});
