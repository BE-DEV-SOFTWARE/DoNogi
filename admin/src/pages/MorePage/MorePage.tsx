import { ConnectedAs, LogOutButton } from "@/components/Account/Account";

// The phone menu: further entries go between the account and the log out button
export const MorePage = () => {
  return (
    <div className="flex flex-1 flex-col items-center gap-4">
      <img src="/Logo.webp" alt="DoNogi" className="mt-4 w-40" />
      <ConnectedAs className="text-center text-sm" />
      <LogOutButton className="mt-auto w-full border bg-white" />
    </div>
  );
};
