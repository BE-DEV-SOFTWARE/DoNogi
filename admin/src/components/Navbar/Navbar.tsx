import { ConnectedAs, LogOutButton } from "@/components/Account/Account";
import { useSession } from "@/auth/useSession";
import { cn } from "@/utils";
import { Link, useLocation } from "react-router-dom";
import { ValidationSVG } from "../SVG/ValidationSVG";
import { AllAdsSVG } from "../SVG/AllAdsSVG";
import { UsersSVG } from "../SVG/UsersSVG";
import { MoreSVG } from "../SVG/MoreSVG";

const navbarLinks = [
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
  {
    title: "Users",
    url: "/users",
    imageComponent: UsersSVG,
    adminOnly: true,
  },
];

// Only in the phone tab bar: the sidebar already shows what it holds
const moreLink = {
  title: "More",
  url: "/more",
  imageComponent: MoreSVG,
};

export const Navbar = () => {
  const { pathname } = useLocation();
  const session = useSession();
  const links = navbarLinks.filter(
    (link) => !link.adminOnly || session?.user.role === "admin",
  );

  return (
    <>
      <aside className="hidden md:fixed md:inset-y-0 md:left-0 md:z-30 md:flex md:w-56 md:flex-col md:bg-white md:shadow-lg">
        <img src="/Logo.webp" alt="DoNogi" className="mx-auto w-32 py-4" />
        <nav aria-label="Main" className="flex flex-col gap-1 pr-4">
          {links.map((item) => {
            const isActive = pathname.startsWith(item.url);
            return (
              <Link
                key={item.url}
                to={item.url}
                aria-current={isActive ? "page" : undefined}
                className={cn(
                  "flex h-10 items-center gap-3 rounded-r-full px-4 text-sm text-(--brown-dark) hover:bg-yellow-100",
                  isActive &&
                    "bg-(--main-orange) font-semibold shadow-sm hover:bg-(--main-orange)",
                )}
              >
                <span className="flex size-6 items-center justify-center [&_svg]:size-full">
                  <item.imageComponent
                    fillColor={isActive ? "#7F1C0B" : "#857369"}
                  />
                </span>
                {item.title}
              </Link>
            );
          })}
        </nav>
        <div className="mt-auto flex flex-col border-t py-2">
          <ConnectedAs className="px-4 text-xs" />
          <LogOutButton className="justify-start" />
        </div>
      </aside>
      {/* Phones: a tab bar within thumb reach, the account is under "More" */}
      <nav
        aria-label="Tabs"
        className="fixed inset-x-0 bottom-0 z-30 flex border-t bg-white pb-[env(safe-area-inset-bottom)] md:hidden"
      >
        {[...links, moreLink].map((item) => {
          const isActive = pathname.startsWith(item.url);
          return (
            <Link
              key={item.url}
              to={item.url}
              aria-current={isActive ? "page" : undefined}
              className={cn(
                "flex h-16 flex-1 flex-col items-center justify-center gap-1 text-xs text-(--pale-grey)",
                isActive && "font-semibold text-(--brown-dark)",
              )}
            >
              <span
                className={cn(
                  "flex h-7 w-14 items-center justify-center rounded-full [&_svg]:size-5",
                  isActive && "bg-(--main-orange)",
                )}
              >
                <item.imageComponent
                  fillColor={isActive ? "#7F1C0B" : "#857369"}
                />
              </span>
              {item.title}
            </Link>
          );
        })}
      </nav>
    </>
  );
};
