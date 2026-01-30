import { createBrowserRouter } from 'react-router-dom'
import HomePage from '@/pages/Home'
import BookDetailPage from '@/pages/BookDetail'
import LibrariesPage from '@/pages/Libraries'
import LibraryDetailPage from '@/pages/LibraryDetail'
import NotificationsPage from '@/pages/Notifications'
import LoginPage from '@/pages/Auth/LoginPage'
import SignupPage from '@/pages/Auth/SignupPage'

const router = createBrowserRouter([
  {
    path: '/',
    element: <HomePage />,
  },
  {
    path: '/books/:id',
    element: <BookDetailPage />,
  },
  {
    path: '/libraries',
    element: <LibrariesPage />,
  },
  {
    path: '/libraries/:id',
    element: <LibraryDetailPage />,
  },
  {
    path: '/notifications',
    element: <NotificationsPage />,
  },
  {
    path: '/login',
    element: <LoginPage />,
  },
  {
    path: '/signup',
    element: <SignupPage />,
  },
])

export default router
