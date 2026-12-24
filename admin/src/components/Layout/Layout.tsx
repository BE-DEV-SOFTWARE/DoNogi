import { useSession } from "@/auth/useSession";
import { Navigate, Outlet } from "react-router-dom";
import { Navbar } from "../Navbar/Navbar";

export const Layout = () => {
  const session = useSession();

  if (!session) {
    return <Navigate to="/login" replace />;
  }

  return (
    <div className="min-h-dvh bg-(--secondary-orange) md:pl-56">
      <Navbar />
      {/* The bottom padding keeps the content above the phone tab bar */}
      <main className="flex min-h-dvh min-w-0 flex-col p-3 pb-[calc(5rem+env(safe-area-inset-bottom))] md:p-6">
        <Outlet />
      </main>
    </div>
  );
};
