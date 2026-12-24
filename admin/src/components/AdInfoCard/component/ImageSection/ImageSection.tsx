interface ImageSectionProps {
  pictures: string[];
}

export const ImageSection = ({ pictures }: ImageSectionProps) => {
  return (
    <div className="flex flex-wrap gap-2 py-3">
      {pictures.map((picUrl) => (
        <img
          alt="image of the lost pet"
          src={picUrl}
          className="size-20 rounded-lg border border-solid border-black/30 object-cover"
          key={picUrl}
        />
      ))}
    </div>
  );
};
