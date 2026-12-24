import { AdDTO } from "@/api/types";
import { DialogClose } from "@/components/Dialog/Dialog";
import { Button } from "@/components/ui/button.tsx";
import { EditAdModal } from "../EditAdModal/EditAdModal";

type EditBtnSetProps = AdDTO;

export const EditBtnSet = (props: EditBtnSetProps) => {
  return (
    <>
      <DialogClose asChild>
        <Button
          variant="secondary"
          className="mx-2 w-86.25 h-15.5 text-xl text-(--brown-dark) font-medium"
        >
          Close
        </Button>
      </DialogClose>

      <EditAdModal {...props} />
    </>
  );
};
