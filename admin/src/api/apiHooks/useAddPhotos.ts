import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { postAdImg } from "../requests/post";

export const useAdPhotos = () => {
  const getAuthHeader = useAuthHeader();
  const queryClient = useQueryClient();

  const { mutateAsync: adImgMutation, isPending: isAdImgPending } = useMutation(
    {
      mutationFn: async ({ id, file }: { id: string; file: File[] }) =>
        await postAdImg(id, file, getAuthHeader()),
      mutationKey: ["addAdImg"],
      onSuccess: () => {
        queryClient.invalidateQueries({
          queryKey: ["allUnverifiedAds"],
        });
        queryClient.invalidateQueries({
          queryKey: ["adsList"],
        });
      },
    },
  );
  return { adImgMutation, isAdImgPending };
};
