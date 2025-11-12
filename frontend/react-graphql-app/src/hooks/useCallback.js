import { useCallback } from 'react';

/**
 * Custom hook for memoizing callback functions
 * Prevents unnecessary re-renders of child components
 */
export const useStableCallback = (callback, deps) => {
  return useCallback(callback, deps);
};

/**
 * Memoized event handlers
 */
export const useEventHandlers = () => {
  const handleClick = useCallback((id) => {
    console.log('Clicked:', id);
    // Handle click logic
  }, []);

  const handleSubmit = useCallback((data) => {
    console.log('Submitted:', data);
    // Handle submit logic
  }, []);

  return { handleClick, handleSubmit };
};

