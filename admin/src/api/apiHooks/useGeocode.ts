import { useQuery } from "@tanstack/react-query";
import { getAddressGeocode } from "../requests/get";

export const useGeocode = (address: string) => {
  const { data, isLoading, refetch } = useQuery({
    queryKey: ["geocode"],
    queryFn: async () => await getAddressGeocode(address),
    enabled: false,
  });

  return {
    lat: data?.results[0]?.geometry.location.lat,
    lng: data?.results[0]?.geometry.location.lng,
    isLoading,
    refetch,
  };
};
