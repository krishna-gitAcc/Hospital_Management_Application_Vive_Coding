import { useRef, useCallback } from 'react';

/**
 * Custom hook for throttling function calls
 * Useful for scroll events, resize events, etc.
 *
 * @param {Function} callback - Function to throttle
 * @param {number} delay - Delay in milliseconds
 * @returns {Function} - Throttled function
 */
export const useThrottle = (callback, delay = 300) => {
  const lastRun = useRef(Date.now());

  return useCallback(
    (...args) => {
      if (Date.now() - lastRun.current >= delay) {
        callback(...args);
        lastRun.current = Date.now();
      }
    },
    [callback, delay]
  );
};

/**
 * Throttled scroll handler
 */
export const useThrottledScroll = (callback, delay = 100) => {
  const throttledCallback = useThrottle(callback, delay);

  const handleScroll = useCallback(() => {
    throttledCallback(window.scrollY);
  }, [throttledCallback]);

  return handleScroll;
};

