# React Optimization Techniques

This document covers all React optimization techniques implemented in the Hospital Management System frontend.

## 📋 Table of Contents

1. [Code Splitting & Lazy Loading](#code-splitting--lazy-loading)
2. [Memoization](#memoization)
3. [Virtualization](#virtualization)
4. [Debouncing & Throttling](#debouncing--throttling)
5. [Error Boundaries](#error-boundaries)
6. [Performance Monitoring](#performance-monitoring)
7. [Bundle Optimization](#bundle-optimization)

---

## 🚀 Code Splitting & Lazy Loading

### React.lazy() for Route-Based Splitting

```javascript
// Instead of:
import PatientDashboard from './pages/patient/Dashboard';

// Use:
const PatientDashboard = React.lazy(() => import('./pages/patient/Dashboard'));
```

**Benefits:**
- Reduces initial bundle size
- Loads components only when needed
- Improves Time to Interactive (TTI)

### Implementation

```javascript
import React, { Suspense, lazy } from 'react';
import { Spin } from 'antd';

const PatientDashboard = lazy(() => import('./pages/patient/Dashboard'));
const DoctorDashboard = lazy(() => import('./pages/doctor/Dashboard'));

function App() {
  return (
    <Suspense fallback={<Spin size="large" />}>
      <Routes>
        <Route path="/patient/*" element={<PatientDashboard />} />
        <Route path="/doctor/*" element={<DoctorDashboard />} />
      </Routes>
    </Suspense>
  );
}
```

### Image Lazy Loading

Use the `LazyImage` component for images:

```javascript
import LazyImage from './components/common/LazyImage';

<LazyImage
  src="/large-image.jpg"
  alt="Description"
  placeholder="/placeholder.jpg"
/>
```

**Benefits:**
- Images load only when visible
- Reduces initial page load time
- Saves bandwidth

---

## 🧠 Memoization

### React.memo() for Component Memoization

Prevents unnecessary re-renders when props haven't changed:

```javascript
import React, { memo } from 'react';

const MemoizedTable = memo(({ data, columns }) => {
  return <Table dataSource={data} columns={columns} />;
}, (prevProps, nextProps) => {
  // Custom comparison
  return prevProps.data === nextProps.data;
});
```

### useMemo() for Expensive Computations

```javascript
import { useMemo } from 'react';

function PatientList({ patients, filter }) {
  const filteredPatients = useMemo(() => {
    return patients.filter(p => p.name.includes(filter));
  }, [patients, filter]);

  return <List dataSource={filteredPatients} />;
}
```

**When to use:**
- Filtering/sorting large arrays
- Complex calculations
- Object/array transformations

### useCallback() for Function Memoization

```javascript
import { useCallback } from 'react';

function ParentComponent() {
  const handleClick = useCallback((id) => {
    // Handle click
  }, []); // Empty deps = function never changes

  return <ChildComponent onClick={handleClick} />;
}
```

**When to use:**
- Passing functions to memoized children
- Event handlers in lists
- Functions in dependency arrays

---

## 📊 Virtualization

### Virtualized Lists

For large lists (100+ items), use virtualization:

```javascript
import VirtualizedList from './components/common/VirtualizedList';

<VirtualizedList
  data={largeArray}
  renderItem={(item) => <ListItem item={item} />}
  itemHeight={50}
  containerHeight={400}
/>
```

**Benefits:**
- Renders only visible items
- Constant performance regardless of list size
- Smooth scrolling

**Libraries:**
- `react-window` - Lightweight
- `react-virtualized` - Feature-rich

---

## ⏱️ Debouncing & Throttling

### Debouncing for Search

```javascript
import { useDebounce } from './hooks/useDebounce';

function SearchComponent() {
  const [searchTerm, setSearchTerm] = useState('');
  const debouncedSearch = useDebounce(searchTerm, 500);

  useEffect(() => {
    // API call only after user stops typing
    searchAPI(debouncedSearch);
  }, [debouncedSearch]);

  return <Input onChange={(e) => setSearchTerm(e.target.value)} />;
}
```

### Throttling for Scroll Events

```javascript
import { useThrottle } from './hooks/useThrottle';

function ScrollComponent() {
  const handleScroll = useThrottle((scrollY) => {
    // Handle scroll - called max once per 100ms
  }, 100);

  return <div onScroll={handleScroll}>Content</div>;
}
```

**When to use:**
- **Debounce**: Search inputs, API calls on input
- **Throttle**: Scroll events, resize events, mouse move

---

## 🛡️ Error Boundaries

### Implementation

```javascript
import ErrorBoundary from './components/common/ErrorBoundary';

function App() {
  return (
    <ErrorBoundary>
      <YourComponent />
    </ErrorBoundary>
  );
}
```

**Benefits:**
- Prevents entire app crash
- Graceful error handling
- User-friendly error messages

---

## 📈 Performance Monitoring

### React DevTools Profiler

1. Install React DevTools browser extension
2. Open Profiler tab
3. Record interactions
4. Analyze component render times

### Performance Metrics

```javascript
// Measure component render time
const startTime = performance.now();
// Component render
const endTime = performance.now();
console.log(`Render time: ${endTime - startTime}ms`);
```

### Web Vitals

Monitor Core Web Vitals:
- **LCP** (Largest Contentful Paint) - < 2.5s
- **FID** (First Input Delay) - < 100ms
- **CLS** (Cumulative Layout Shift) - < 0.1

---

## 📦 Bundle Optimization

### Code Splitting Strategy

```javascript
// Route-based splitting
const routes = {
  '/patient': () => import('./pages/patient'),
  '/doctor': () => import('./pages/doctor'),
  '/admin': () => import('./pages/admin'),
};
```

### Tree Shaking

Ensure you're using ES6 imports:

```javascript
// ✅ Good - Tree shakeable
import { Button } from 'antd';

// ❌ Bad - Imports entire library
import * as antd from 'antd';
```

### Bundle Analysis

```bash
# Analyze bundle size
npm run build
npx source-map-explorer 'build/static/js/*.js'
```

### Compression

Enable gzip/brotli compression in production:
- Nginx: `gzip on;`
- Express: `compression` middleware

---

## 🎯 Best Practices Summary

### ✅ DO

1. **Use React.memo()** for expensive components
2. **Lazy load routes** and heavy components
3. **Debounce search inputs** and API calls
4. **Virtualize long lists** (100+ items)
5. **Memoize expensive calculations**
6. **Use Error Boundaries** for error handling
7. **Code split** by route/feature
8. **Optimize images** (lazy load, WebP format)

### ❌ DON'T

1. **Don't over-memoize** - Only when needed
2. **Don't create functions in render** - Use useCallback
3. **Don't inline objects/arrays** in props
4. **Don't load all data upfront** - Use pagination
5. **Don't ignore bundle size** - Monitor regularly

---

## 🔧 Optimization Checklist

- [ ] Implemented React.lazy() for routes
- [ ] Added React.memo() to expensive components
- [ ] Used useMemo() for filtered/sorted lists
- [ ] Used useCallback() for event handlers
- [ ] Implemented debouncing for search
- [ ] Added Error Boundaries
- [ ] Lazy loaded images
- [ ] Virtualized long lists
- [ ] Optimized bundle size
- [ ] Enabled code splitting
- [ ] Added performance monitoring

---

## 📚 Additional Resources

- [React Performance Optimization](https://react.dev/learn/render-and-commit)
- [Web.dev Performance](https://web.dev/performance/)
- [React DevTools](https://react.dev/learn/react-developer-tools)
- [Bundle Analyzer](https://www.npmjs.com/package/webpack-bundle-analyzer)

---

## 🎓 Key Takeaways

1. **Measure First**: Use React DevTools Profiler
2. **Optimize Incrementally**: Don't optimize prematurely
3. **Focus on User Experience**: Fast initial load > fast everything
4. **Monitor Bundle Size**: Keep it under 200KB gzipped
5. **Test on Real Devices**: Mobile performance matters

