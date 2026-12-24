import { useQuery } from "@tanstack/react-query";
import { useAuthHeader } from "react-auth-kit";
import { getUnverifiedAds } from "../requests/get";

export const useUnverifiedAds = () => {
  const getAuthHeader = useAuthHeader();

  const { data, isLoading, isFetching } = useQuery({
    queryFn: async () => await getUnverifiedAds(getAuthHeader()),
    queryKey: ["allUnverifiedAds"],
  });

  return { data, isLoading, isFetching };
};
