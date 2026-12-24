import { Layout } from "@/components/Layout/Layout";
import { AdsUserTable } from "@/pages/AdsTablePage/AdsTablePage";
import { LoginPage } from "@/pages/LoginPage/LoginPage";
import { UsersTablePage } from "@/pages/UsersTablePage/UsersTablePage";
import { createBrowserRouter, RouterProvider } from "react-router-dom";
import { ValidationPage } from "./pages/ValidationPage/ValidationPage";
import { ErrorPage } from "./pages/ErrorPage/ErrorPage";
import { MorePage } from "./pages/MorePage/MorePage";
import { HomePage } from "./pages/HomePage/HomePage";

const router = createBrowserRouter([
  {
    element: <Layout />,
    errorElement: <ErrorPage />,
    children: [
      {
        path: "/",
        element: <HomePage />,
      },
      {
        path: "/users",
        element: <UsersTablePage />,
      },
      {
        path: "/ads",
        element: <AdsUserTable />,
      },
      {
        path: "/more",
        element: <MorePage />,
      },
      {
        path: "/validation",
        element: <ValidationPage />,
      },
    ],
  },
  {
    path: "/login",
    element: <LoginPage />,
  },
]);

export const App = () => <RouterProvider router={router} />;
