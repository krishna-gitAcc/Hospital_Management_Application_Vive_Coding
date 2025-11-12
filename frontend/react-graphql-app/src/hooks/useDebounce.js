import { useState, useEffect } from 'react';

/**
 * Custom hook for debouncing values
 * Useful for search inputs, API calls, etc.
 *
 * @param {*} value - The value to debounce
 * @param {number} delay - Delay in milliseconds
 * @returns {*} - Debounced value
 */
export const useDebounce = (value, delay = 500) => {
  const [debouncedValue, setDebouncedValue] = useState(value);

  useEffect(() => {
    const handler = setTimeout(() => {
      setDebouncedValue(value);
    }, delay);

    return () => {
      clearTimeout(handler);
    };
  }, [value, delay]);

  return debouncedValue;
};

/**
 * Debounced search hook
 */
export const useDebouncedSearch = (searchTerm, delay = 500) => {
  const debouncedSearchTerm = useDebounce(searchTerm, delay);
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (debouncedSearchTerm) {
      setLoading(true);
      // Perform search API call here
      // Simulated delay
      setTimeout(() => {
        setResults([]);
        setLoading(false);
      }, 300);
    } else {
      setResults([]);
    }
  }, [debouncedSearchTerm]);

  return { results, loading };
};

