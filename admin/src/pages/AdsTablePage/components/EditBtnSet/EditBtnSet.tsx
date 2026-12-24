import { AdDTO } from "@/api/types";
import { DialogClose } from "@/components/Dialog/Dialog";
import { Button } from "@/components/ui/button.tsx";
import { EditAdModal } from "../EditAdModal/EditAdModal";

type EditBtnSetProps = AdDTO;

export const EditBtnSet = (props: EditBtnSetProps) => {
  return (
    <div className="flex w-full justify-end gap-2">
      <DialogClose asChild>
        <Button variant="secondary" className="text-(--brown-dark)">
          Close
        </Button>
      </DialogClose>

      <EditAdModal {...props} />
    </div>
  );
};
