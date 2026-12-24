import { AdDTO } from "@/api/requests/types/get.types";
import { AdInfoCard } from "@/components/AdInfoCard/AdInfoCard";
import { Button } from "@/components/Button/Button";
import {
  Dialog,
  DialogContent,
  DialogTrigger,
} from "@/components/Dialog/Dialog";
import { EditBtnSet } from "../EditBtnSet/EditBtnSet";
import "./AdModal.module.scss";

type AdModalProps = AdDTO;

export const AdModal = (props: AdModalProps) => {
  return (
    <Dialog>
      <DialogTrigger asChild>
        <Button
          variant="ghost"
          className="bg-slate-100 h-14 w-36 font-thin text-[--brown-dark]"
        >
          See more
        </Button>
      </DialogTrigger>
      <DialogContent className="max-w-[95.375rem] bg-transparent p-0">
        <AdInfoCard {...props}>
          <EditBtnSet {...props} />
        </AdInfoCard>
      </DialogContent>
    </Dialog>
  );
};
