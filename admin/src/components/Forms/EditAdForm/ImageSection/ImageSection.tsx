import { useDeleteAdPicture } from "@/api/apiHooks/useDeleteAdPicture";
import { useEffect, useState } from "react";

export const ImageSection = ({ pictures }: { pictures: string[] }) => {
  const [picturesUrls, setPictureUrls] = useState<string[]>(pictures);
  const { mutateAsync } = useDeleteAdPicture();

  const handleDeletePicture = async (pictureUrl: string) => {
    if (window.confirm("Are you sure? This operation is permanent.")) {
      await mutateAsync(pictureUrl);
      pictures = pictures.filter((item) => item !== pictureUrl);
      setPictureUrls(pictures);
    }
  };

  useEffect(() => {
    setPictureUrls(pictures);
  }, [pictures]);

  return (
    <div className="flex flex-wrap gap-4">
      {picturesUrls &&
        picturesUrls.map((item) => (
          <div className="relative">
            <img
              src="/Photo-x-mark-button.svg"
              className="absolute cursor-pointer top-[-0.625rem] left-[5rem]"
              onClick={() => {
                handleDeletePicture(item);
              }}
              key={`${item} - delete`}
            />
            <img
              src={item}
              className="w-[5.90625rem] h-[7.875rem] border-black border-solid border rounded-xl"
              key={item}
            />
          </div>
        ))}
    </div>
  );
};
