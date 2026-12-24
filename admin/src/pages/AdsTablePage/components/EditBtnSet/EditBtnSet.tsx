import { AdDTO } from "@/api/requests/types/get.types";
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
          className="mx-2 w-[21.5625rem] h-[3.875rem] text-xl text-[--brown-dark] font-medium"
        >
          Close
        </Button>
      </DialogClose>

      <EditAdModal {...props} />
    </>
  );
};
