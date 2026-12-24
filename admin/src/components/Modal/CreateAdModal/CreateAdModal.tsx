import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogTrigger } from "@/components/ui/dialog";
import { cn } from "@/utils";
import styles from "./CreateAdModal.module.scss";
import { useAdPhotos } from "@/api/apiHooks/useAddPhotos";
import { useCreateAd } from "@/api/apiHooks/useCreateAd";
import { CreateForm } from "@/components/Forms/CreateForm/CreateForm";
import { AdFormValues } from "@/components/Forms/types/AdForm.types";
import { useState } from "react";

export const CreateAdModal = () => {
  const { adInfoMutation, isAdInfoPending } = useCreateAd();
  const { adImgMutation, isAdImgPending } = useAdPhotos();
  const [isOpen, setIsOpen] = useState(false);

  const handleSubmit = async ({
    gender,
    breed,
    colors,
    petSize,
    petType,
    lat,
    lng,
    adType,
    date,
    description,
    address,
    file,
  }: AdFormValues) => {
    try {
      const { id } = await adInfoMutation({
        gender,
        breed,
        colors,
        petSize,
        petType,
        adType,
        date,
        description,
        address,
        coordinates: { lat, lng },
      });

      await adImgMutation({ id, file });
      setIsOpen(false);
    } catch (e) {
      throw Error("Ad creation failed!");
    }
  };

  const isLoading = isAdImgPending || isAdInfoPending;

  return (
    <Dialog open={isOpen}>
      <DialogTrigger asChild>
        <Button
          disabled={false}
          className="text-[20px] font-medium bg-gradient-to-tr from-[#9d3c27] from-30% to-[#e28800] to-80% h-[3.5rem] w-[14.25rem] rounded-full"
          onClick={() => {
            setIsOpen(true);
          }}
        >
          <img src="/plus-regular.svg" className="px-2" />
          Add new ad
        </Button>
      </DialogTrigger>
      <DialogContent
        className={cn(
          "max-w-[95.375rem] bg-transparent p-0",
          styles.dialogContent,
        )}
      >
        <div>
          <CreateForm
            setIsOpen={setIsOpen}
            onFormSubmit={handleSubmit}
            isLoading={isLoading}
          />
        </div>
      </DialogContent>
    </Dialog>
  );
};
