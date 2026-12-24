import { Skeleton } from "../Skeleton/Skeleton";

export const TableLoader = () => {
  return (
    <div className="w-full px-4">
      <Skeleton className="h-10 my-3 px-4 w-full" />
      <Skeleton className="h-10 my-3 px-4 w-full" />
      <Skeleton className="h-10 my-3 px-4 w-full" />
      <Skeleton className="h-10 my-3 px-4 w-full" />
      <Skeleton className="h-10 my-3 px-4 w-full" />
    </div>
  );
};
