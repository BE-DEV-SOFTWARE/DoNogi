import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { putVerifyAd } from "../requests/put";

export const useVerifyAd = () => {
  const getAuthHeader = useAuthHeader();
  const queryClient = useQueryClient();

  const result = useMutation({
    mutationFn: async (adId: string) =>
      await putVerifyAd(adId, getAuthHeader()),
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["allUnverifiedAds"],
      });
    },
  });

  return {
    ...result,
  };
};
