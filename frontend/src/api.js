import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true, // Sends the JSESSIONID OAuth2 cookie on every request
});

export default api;