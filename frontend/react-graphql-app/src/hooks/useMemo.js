import { useMemo } from 'react';

/**
 * Custom hook for memoizing expensive computations
 * Use this when you have expensive calculations that don't need to run on every render
 */
export const useExpensiveComputation = (data, computeFn) => {
  return useMemo(() => {
    return computeFn(data);
  }, [data, computeFn]);
};

/**
 * Memoize filtered/sorted lists
 */
export const useFilteredList = (list, filterFn, sortFn) => {
  return useMemo(() => {
    let filtered = list;
    if (filterFn) {
      filtered = list.filter(filterFn);
    }
    if (sortFn) {
      filtered = [...filtered].sort(sortFn);
    }
    return filtered;
  }, [list, filterFn, sortFn]);
};

