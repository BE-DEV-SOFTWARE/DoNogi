import { Loader } from "../Loader/Loader";

export const LoaderWithOverlay = () => {
  return (
    <div className="w-full h-full flex justify-center fixed top-0 left-0 items-center">
      <Loader />
    </div>
  );
};
