// Manual mock for react-router-dom
export const useNavigate = () => jest.fn();
// Default mock implementation
export const useParams = jest.fn(() => ({ poolId: '1' }));
