import { AdDTO } from "@/api/types";
import { EditAdForm } from "@/components/Forms/EditAdForm/EditAdForm";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogTrigger } from "@/components/ui/dialog";
import { cn } from "@/utils";
import styles from "./EditAdModal.module.css";
import { useState } from "react";

type EditAdModalProps = AdDTO;

export const EditAdModal = (props: EditAdModalProps) => {
  const [isOpen, setIsOpen] = useState(false);

  return (
    <Dialog open={isOpen} onOpenChange={setIsOpen}>
      <DialogTrigger asChild>
        <Button className="gap-2 bg-(--pastel-blue) text-(--pastel-blue-accent) hover:bg-blue-200">
          <img src="/pen-regular.svg" alt="" className="size-4" />
          Edit
        </Button>
      </DialogTrigger>
      <DialogContent
        className={cn(
          "max-w-4xl border-0 bg-transparent p-0 shadow-none",
          styles.dialogContent,
        )}
      >
        <EditAdForm {...props} setIsOpen={setIsOpen} />
      </DialogContent>
    </Dialog>
  );
};
