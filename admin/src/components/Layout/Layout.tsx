import { useIsAuthenticated } from "react-auth-kit";
import { Navigate, Outlet } from "react-router-dom";
import { Navbar } from "../Navbar/Navbar";

export const Layout = () => {
  const isAuthenticated = useIsAuthenticated();

  if (!isAuthenticated()) {
    return <Navigate to="/login" />;
  }

  return (
    <div className="min-h-screen min-w-screen grid grid-cols-[20.625rem_1fr] grid-rows-[1fr] bg-[--secondary-orange]">
      <Navbar />
      <div className="p-9 col-start-2 flex flex-col">
        <Outlet />
      </div>
    </div>
  );
};
