import { App } from "@/App.tsx";
import { postRefreshToken } from "@/api/requests/post.ts";
import "@/global.css";
import {
  AUTH_TOKEN_EXP_TIME_IN_MIN,
  REFRESH_TOKEN_EXP_TIME_IN_MIN,
} from "@/helpers/consts.ts";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";
import React from "react";
import { AuthProvider, createRefresh } from "react-auth-kit";
import ReactDOM from "react-dom/client";
import { ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.min.css";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: false,
      refetchOnWindowFocus: false,
    },
  },
});

const refreshApi = createRefresh({
  interval: 60, // in minutes
  refreshApiCallback: async ({ authToken, refreshToken }) => {
    try {
      const response = await postRefreshToken(authToken, refreshToken);
      return {
        isSuccess: true,
        newAuthToken: response.token,
        newAuthTokenExpireIn: AUTH_TOKEN_EXP_TIME_IN_MIN,
        newRefreshToken: response.refreshToken,
        newRefreshTokenExpiresIn: REFRESH_TOKEN_EXP_TIME_IN_MIN,
      };
    } catch (error) {
      console.error(error);
      return {
        isSuccess: false,
        newAuthToken: "",
      };
    }
  },
});

const isDevEnv = Boolean(import.meta.env.VITE_DEV_MODE);

ReactDOM.createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <QueryClientProvider client={queryClient}>
      <AuthProvider
        authType={"cookie"}
        authName={"_auth"}
        cookieDomain={window.location.hostname}
        cookieSecure={window.location.protocol === "https:"}
        refresh={refreshApi}
      >
        <App />
        {isDevEnv ? <ReactQueryDevtools initialIsOpen={false} /> : null}
        <ToastContainer />
      </AuthProvider>
    </QueryClientProvider>
  </React.StrictMode>,
);
