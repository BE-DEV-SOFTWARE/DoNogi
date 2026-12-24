import { Button } from "@/components/Button/Button";
import styles from "@/components/Navbar/Navbar.module.scss";
import { Separator } from "@/components/Separator/Separator";
import { useSignOut } from "react-auth-kit";
import { Link, useLocation } from "react-router-dom";
import { ValidationSVG } from "../SVG/ValidationSVG";
import { AllAdsSVG } from "../SVG/AllAdsSVG";
import { UsersSVG } from "../SVG/UsersSVG";

const navbarLinks = [
  {
    title: "Users",
    url: "/users",
    imageComponent: UsersSVG,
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
  const signOut = useSignOut();

  return (
    <nav className="h-[100vh] shadow-xl pt-5 pb-7 w-[20.625rem] fixed z-30 bg-white flex flex-col">
      <img src="/Logo.webp" className="py-5 w-full" />
      <div className="flex flex-col h-full justify-between">
        <div className="flex flex-col py-2 gap-7 pr-11">
          <Separator />
          {navbarLinks.map((item) => (
            <Link
              key={item.title}
              className={
                pathname.includes(item.url) ? styles.linkActive : styles.link
              }
              to={item.url}
            >
              {
                <item.imageComponent
                  fillColor={
                    pathname.includes(item.url) ? "#7F1C0B" : "#857369"
                  }
                />
              }
              <p>{item.title}</p>
            </Link>
          ))}
        </div>
        <div className="pr-11">
          <Separator />
          <Button
            onClick={() => signOut()}
            variant="ghost"
            className="w-full h-full text-[#857369]"
          >
            Log out
            <div className="ml-5 border border-solid rounded-full border-[#F5F5F5]">
              <img src="/Icon.svg" className="p-3" />
            </div>
          </Button>
        </div>
      </div>
    </nav>
  );
};
