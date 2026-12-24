import { Button } from "@/components/Button/Button";
import { Separator } from "@/components/Separator/Separator";
import { setSession } from "@/auth/session";
import { useSession } from "@/auth/useSession";
import { cn } from "@/utils";
import { Link, useLocation } from "react-router-dom";
import { ValidationSVG } from "../SVG/ValidationSVG";
import { AllAdsSVG } from "../SVG/AllAdsSVG";
import { UsersSVG } from "../SVG/UsersSVG";

const navbarLinks = [
  {
    title: "Users",
    url: "/users",
    imageComponent: UsersSVG,
    adminOnly: true,
  },
  {
    title: "Validation",
    url: "/validation",
    imageComponent: ValidationSVG,
  },
  {
    title: "All ads",
    url: "/ads",
    imageComponent: AllAdsSVG,
  },
];

export const Navbar = () => {
  const { pathname } = useLocation();
  const session = useSession();
  const links = navbarLinks.filter(
    (link) => !link.adminOnly || session?.user.role === "admin",
  );

  return (
    <nav className="h-screen shadow-xl pt-5 pb-7 w-82.5 fixed z-30 bg-white flex flex-col">
      <img src="/Logo.webp" alt="DoNogi" className="py-5 w-full" />
      <div className="flex flex-col h-full justify-between">
        <div className="flex flex-col py-2 gap-7 pr-11">
          <Separator />
          {links.map((item) => (
            <Link
              key={item.title}
              className={cn(
                "relative flex h-[69px] items-center space-x-5 rounded-r-full px-5 py-4 text-(--brown-dark) hover:bg-yellow-100",
                pathname.includes(item.url) &&
                  "border-2 border-white bg-(--main-orange) font-bold shadow-xs drop-shadow-[0_15px_15px_rgba(226,136,0,0.33)] hover:bg-(--main-orange)",
              )}
              to={item.url}
            >
              <item.imageComponent
                fillColor={pathname.includes(item.url) ? "#7F1C0B" : "#857369"}
              />
              <p>{item.title}</p>
            </Link>
          ))}
        </div>
        <div className="pr-11">
          <Separator />
          <Button
            onClick={() => setSession(null)}
            variant="ghost"
            className="w-full h-full text-[#857369]"
          >
            Log out
            <div className="ml-5 border border-solid rounded-full border-[#F5F5F5]">
              <img src="/Icon.svg" alt="" className="p-3" />
            </div>
          </Button>
        </div>
      </div>
    </nav>
  );
};
