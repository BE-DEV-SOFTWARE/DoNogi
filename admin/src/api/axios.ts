import axios, { AxiosError } from "axios";
import { toast } from "react-toastify";
/**
 * Is the main instance of axios. Use as a main API of axios.
 */
export const api = axios.create({
  baseURL: import.meta.env.VITE_BASE_API_URL,
});

api.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    toast.error(error.message, {
      position: "bottom-right",
      autoClose: 5000,
      hideProgressBar: false,
      closeOnClick: true,
      pauseOnHover: true,
      draggable: true,
      progress: undefined,
    });

    throw error;
  },
);

export const geocodeApi = axios.create({
  baseURL: import.meta.env.VITE_GEOCODE_API_URL,
});
