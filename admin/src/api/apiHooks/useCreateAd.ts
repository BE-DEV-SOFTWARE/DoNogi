import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { postNewAd } from "../requests/post";
import { CreateAdDTO } from "../requests/types/post.types";
import { toast } from "react-toastify";

export const useCreateAd = () => {
  const getAuthHeader = useAuthHeader();
  const queryClient = useQueryClient();

  const { mutateAsync: adInfoMutation, isPending: isAdInfoPending } =
    useMutation({
      mutationFn: async (adInfo: CreateAdDTO) =>
        await postNewAd(adInfo, getAuthHeader()),
      mutationKey: ["createAd"],
      onSuccess: () => {
        toast.success("Ad created!", {
          position: "bottom-right",
          autoClose: 5000,
          hideProgressBar: false,
          closeOnClick: true,
          pauseOnHover: true,
          draggable: true,
          progress: undefined,
        });

        queryClient.invalidateQueries({
          queryKey: ["allUnverifiedAds"],
        });
        queryClient.invalidateQueries({
          queryKey: ["adsList"],
        });
      },
    });

  return { adInfoMutation, isAdInfoPending };
};
