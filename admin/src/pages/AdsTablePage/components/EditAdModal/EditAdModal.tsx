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
        <Button className="bg-(--pastel-blue) hover:bg-blue-200 text-(--pastel-blue-accent) mx-2 w-86.25 h-15.5 text-xl font-medium col-start-2">
          <img src="/pen-regular.svg" className="px-2" />
          Edit
        </Button>
      </DialogTrigger>
      <DialogContent
        className={cn("max-w-381.5 bg-transparent p-0", styles.dialogContent)}
      >
        <EditAdForm {...props} setIsOpen={setIsOpen} />
      </DialogContent>
    </Dialog>
  );
};
