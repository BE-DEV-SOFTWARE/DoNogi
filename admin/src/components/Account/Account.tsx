import { setSession } from "@/auth/session";
import { useSession } from "@/auth/useSession";
import { Button } from "@/components/Button/Button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { cn } from "@/utils";
import { useState } from "react";

export const ConnectedAs = ({ className }: { className?: string }) => {
  const session = useSession();

  return (
    <p className={cn("break-all text-(--pale-grey)", className)}>
      Connected as:
      <br />
      {session?.user.email}
    </p>
  );
};

export const LogOutButton = ({ className }: { className?: string }) => {
  const session = useSession();
  const [isConfirming, setIsConfirming] = useState(false);

  return (
    <>
      <Button
        onClick={() => setIsConfirming(true)}
        variant="ghost"
        className={cn("gap-2 text-(--brown-dark)", className)}
      >
        <img src="/Icon.svg" alt="" className="size-4" />
        Log out
      </Button>
      <Dialog open={isConfirming} onOpenChange={setIsConfirming}>
        <DialogContent className="max-w-xs rounded-lg bg-white">
          <DialogHeader>
            <DialogTitle className="text-(--brown-dark)">Log out?</DialogTitle>
            <DialogDescription className="break-words">
              You are connected as {session?.user.email}. You will need a new
              email code to sign in again.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter className="gap-2 sm:space-x-0">
            <Button variant="outline" onClick={() => setIsConfirming(false)}>
              Cancel
            </Button>
            <Button
              className="bg-linear-to-r from-[#9d3c27] to-[#e28800] text-white"
              onClick={() => setSession(null)}
            >
              Log out
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </>
  );
};
