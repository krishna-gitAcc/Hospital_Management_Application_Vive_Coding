import { ApolloClient, InMemoryCache, createHttpLink } from '@apollo/client';
import { setContext } from '@apollo/client/link/context';

const httpLink = createHttpLink({
  uri: 'http://localhost:8080/graphql',
});

const authLink = setContext((_, { headers }) => {
  const token = localStorage.getItem('token');
  return {
    headers: {
      ...headers,
      authorization: token ? `Bearer ${token}` : '',
    },
  };
});

// Optimized Apollo Client with caching
export const apolloClient = new ApolloClient({
  link: authLink.concat(httpLink),
  cache: new InMemoryCache({
    typePolicies: {
      Query: {
        fields: {
          patients: {
            // Merge function for pagination
            merge(existing = [], incoming) {
              return [...existing, ...incoming];
            },
          },
          doctors: {
            merge(existing = [], incoming) {
              return [...existing, ...incoming];
            },
          },
        },
      },
    },
  }),
  // Performance optimizations
  defaultOptions: {
    watchQuery: {
      fetchPolicy: 'cache-and-network', // Use cache when available
      errorPolicy: 'all',
    },
    query: {
      fetchPolicy: 'cache-first', // Use cache first
      errorPolicy: 'all',
    },
  },
});
