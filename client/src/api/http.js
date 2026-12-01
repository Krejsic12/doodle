// HTTP client configuration using Axios for making API requests

import axios from "axios";

const api = axios.create({
  baseURL: "/rest/api",
  timeout: 15000
});

export default api;
