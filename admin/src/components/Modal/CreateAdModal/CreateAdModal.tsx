import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogTrigger } from "@/components/ui/dialog";
import { cn } from "@/utils";
import styles from "./CreateAdModal.module.css";
import { useCreateAd } from "@/api/hooks";
import { CreateForm } from "@/components/Forms/CreateForm/CreateForm";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";
import { useState } from "react";

export const CreateAdModal = () => {
  const createAd = useCreateAd();
  const [isOpen, setIsOpen] = useState(false);

  const handleSubmit = ({ lat, lng, file, ...ad }: AdFormValues) =>
    createAd.mutate(
      { ad: { ...ad, coordinates: { lat, lng } }, files: file },
      { onSuccess: () => setIsOpen(false) },
    );

  return (
    <Dialog open={isOpen} onOpenChange={setIsOpen}>
      <DialogTrigger asChild>
        <Button className="text-[20px] font-medium bg-linear-to-tr from-[#9d3c27] from-30% to-[#e28800] to-80% h-14 w-57 rounded-full">
          <img src="/plus-regular.svg" className="px-2" />
          Add new ad
        </Button>
      </DialogTrigger>
      <DialogContent
        className={cn("max-w-381.5 bg-transparent p-0", styles.dialogContent)}
      >
        <div>
          <CreateForm
            setIsOpen={setIsOpen}
            onFormSubmit={handleSubmit}
            isLoading={createAd.isPending}
          />
        </div>
      </DialogContent>
    </Dialog>
  );
};
