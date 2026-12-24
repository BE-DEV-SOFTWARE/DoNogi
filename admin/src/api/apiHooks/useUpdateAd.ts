import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { putUpdateAd } from "../requests/put";
import { UpdateAdDTO } from "../requests/types/put.types";
import { toast } from "react-toastify";

export const useUpdateAd = () => {
  const getAuthHeader = useAuthHeader();
  const queryClient = useQueryClient();

  const result = useMutation({
    mutationFn: async ({ adId, ad }: { adId: string; ad: UpdateAdDTO }) =>
      await putUpdateAd(adId, ad, getAuthHeader()),
    onSuccess: () => {
      toast.success("Ad updated!", {
        position: "bottom-right",
        autoClose: 5000,
        hideProgressBar: false,
        closeOnClick: true,
        pauseOnHover: true,
        draggable: true,
        progress: undefined,
      });

      queryClient.invalidateQueries({ queryKey: ["adsList"] });
      queryClient.invalidateQueries({ queryKey: ["allUnverifiedAds"] });
    },
  });

  return {
    ...result,
  };
};
