interface ImageSectionProps {
  pictures: string[];
}

export const ImageSection = ({ pictures }: ImageSectionProps) => {
  return (
    <div className="flex flex-wrap gap-4 pb-10">
      {pictures.map((picUrl) => (
        <img
          alt="image of the lost pet"
          src={picUrl}
          className="w-[5.90625rem] h-[7.875rem] border-black border-solid border rounded-xl"
          key={picUrl}
        />
      ))}
    </div>
  );
};
