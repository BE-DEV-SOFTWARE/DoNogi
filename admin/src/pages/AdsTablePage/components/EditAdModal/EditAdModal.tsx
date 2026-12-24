import { AdDTO } from "@/api/requests/types/get.types";
import { EditAdForm } from "@/components/Forms/EditAdForm/EditAdForm";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogTrigger } from "@/components/ui/dialog";
import { cn } from "@/utils";
import styles from "./EditAdModal.module.scss";
import { useState } from "react";

type EditAdModalProps = AdDTO;

export const EditAdModal = (props: EditAdModalProps) => {
  const [isOpen, setIsOpen] = useState(false);

  return (
    <Dialog open={isOpen}>
      <DialogTrigger asChild>
        <Button
          disabled={false}
          className="bg-[--pastel-blue] hover:bg-blue-200 text-[--pastel-blue-accent] mx-2 w-[21.5625rem] h-[3.875rem] text-xl font-medium col-start-2"
          onClick={() => {
            setIsOpen(true);
          }}
        >
          <img src="/pen-regular.svg" className="px-2" />
          Edit
        </Button>
      </DialogTrigger>
      <DialogContent
        className={cn(
          "max-w-[95.375rem] bg-transparent p-0",
          styles.dialogContent,
        )}
      >
        <EditAdForm {...props} setIsOpen={setIsOpen} />
      </DialogContent>
    </Dialog>
  );
};
