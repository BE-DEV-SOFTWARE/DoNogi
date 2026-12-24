import { useDeleteAdPicture } from "@/api/hooks";

interface ImageSectionProps {
  adId: string;
  pictures: string[];
}

export const ImageSection = ({ adId, pictures }: ImageSectionProps) => {
  const deletePicture = useDeleteAdPicture();

  const handleDelete = (url: string) => {
    if (window.confirm("Are you sure? This operation is permanent.")) {
      deletePicture.mutate({ id: adId, url });
    }
  };

  return (
    <div className="flex flex-wrap gap-4">
      {pictures.map((url) => (
        <div className="relative" key={url}>
          <button
            type="button"
            className="absolute -top-2.5 left-20"
            disabled={deletePicture.isPending}
            onClick={() => handleDelete(url)}
          >
            <img src="/Photo-x-mark-button.svg" alt="Delete photo" />
          </button>
          <img
            src={url}
            alt=""
            className="w-[5.90625rem] h-[7.875rem] border-black border rounded-xl"
          />
        </div>
      ))}
    </div>
  );
};
