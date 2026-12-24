import { AdDTO } from "@/api/types";
import { AdInfoCard } from "@/components/AdInfoCard/AdInfoCard";
import { Button } from "@/components/Button/Button";
import {
  Dialog,
  DialogContent,
  DialogTrigger,
} from "@/components/Dialog/Dialog";
import { EditBtnSet } from "../EditBtnSet/EditBtnSet";

type AdModalProps = AdDTO;

export const AdModal = (props: AdModalProps) => {
  return (
    <Dialog>
      <DialogTrigger asChild>
        <Button
          variant="ghost"
          className="bg-slate-100 md:h-8 text-(--brown-dark)"
        >
          See more
        </Button>
      </DialogTrigger>
      <DialogContent className="max-w-4xl border-0 bg-transparent p-0 shadow-none">
        <AdInfoCard {...props}>
          <EditBtnSet {...props} />
        </AdInfoCard>
      </DialogContent>
    </Dialog>
  );
};
