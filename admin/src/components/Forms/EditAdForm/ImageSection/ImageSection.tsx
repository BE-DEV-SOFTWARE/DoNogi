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
    <div className="flex flex-wrap gap-3 pt-3">
      {pictures.map((url) => (
        <div className="relative" key={url}>
          <button
            type="button"
            className="absolute -top-3 -right-3 flex size-8 items-center justify-center"
            disabled={deletePicture.isPending}
            onClick={() => handleDelete(url)}
          >
            <img
              src="/Photo-x-mark-button.svg"
              alt="Delete photo"
              className="size-6"
            />
          </button>
          <img
            src={url}
            alt=""
            className="size-20 rounded-lg border border-black/30 object-cover"
          />
        </div>
      ))}
    </div>
  );
};
