import { App } from "@/App.tsx";
import "@/global.css";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { ToastContainer } from "react-toastify";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: false,
      refetchOnWindowFocus: false,
    },
  },
});

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <QueryClientProvider client={queryClient}>
      <App />
      {import.meta.env.VITE_DEV_MODE ? (
        <ReactQueryDevtools initialIsOpen={false} />
      ) : null}
      <ToastContainer position="bottom-right" />
    </QueryClientProvider>
  </StrictMode>,
);
