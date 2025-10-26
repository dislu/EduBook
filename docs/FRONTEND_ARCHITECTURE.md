# EduBook Frontend Architecture

## Table of Contents
1. [Overview](#overview)
2. [Component Structure](#component-structure)
3. [State Management](#state-management)
4. [Routing Strategy](#routing-strategy)
5. [UI/UX Design System](#uiux-design-system)
6. [Performance Optimization](#performance-optimization)
7. [Security Considerations](#security-considerations)

---

## Overview

The EduBook frontend is built as a modern React Single Page Application (SPA) using Material-UI for consistent design and user experience. The application follows component-based architecture with clear separation of concerns.

### Frontend Technology Stack
- **React 18.2+**: Core UI framework with hooks and functional components
- **Material-UI 5.10+**: Comprehensive UI component library
- **React Router 6.4+**: Client-side routing and navigation
- **Axios 0.27+**: HTTP client for API communication
- **Create React App 5.0+**: Build tooling and development server

---

## Component Structure

### Application Hierarchy

```
src/
├── components/
│   ├── common/              # Reusable UI components
│   │   ├── Layout.jsx
│   │   ├── Header.jsx
│   │   ├── Footer.jsx
│   │   ├── LoadingSpinner.jsx
│   │   └── ErrorBoundary.jsx
│   ├── auth/               # Authentication components
│   │   ├── Login.jsx
│   │   ├── Register.jsx
│   │   └── ForgotPassword.jsx
│   ├── courses/            # Course-related components
│   │   ├── CourseList.jsx
│   │   ├── CourseCard.jsx
│   │   ├── CourseDetails.jsx
│   │   └── CourseEnrollment.jsx
│   ├── tests/              # Test-taking components
│   │   ├── TestList.jsx
│   │   ├── TestTaking.jsx
│   │   ├── TestResults.jsx
│   │   └── QuestionCard.jsx
│   ├── profile/            # User profile components
│   │   ├── ProfileInfo.jsx
│   │   ├── PasswordChange.jsx
│   │   ├── Preferences.jsx
│   │   └── Progress.jsx
│   └── admin/              # Administrative components
│       ├── Dashboard.jsx
│       ├── UserManagement.jsx
│       ├── CourseManagement.jsx
│       └── Analytics.jsx
├── services/               # API service layer
│   ├── api.js
│   ├── authService.js
│   ├── courseService.js
│   ├── testService.js
│   └── userService.js
├── contexts/               # React contexts
│   ├── AuthContext.jsx
│   ├── ThemeContext.jsx
│   └── NotificationContext.jsx
├── utils/                  # Utility functions
│   ├── validators.js
│   ├── formatters.js
│   ├── constants.js
│   └── helpers.js
├── hooks/                  # Custom React hooks
│   ├── useAuth.js
│   ├── useApi.js
│   └── useLocalStorage.js
└── assets/                 # Static assets
    ├── images/
    ├── icons/
    └── styles/
```

### Component Design Patterns

#### Container vs Presentational Components

```jsx
// Container Component (Smart Component)
const CoursePage = () => {
    const [course, setCourse] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const { id } = useParams();
    
    useEffect(() => {
        const fetchCourse = async () => {
            try {
                setLoading(true);
                const courseData = await CourseService.getCourse(id);
                setCourse(courseData);
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };
        
        fetchCourse();
    }, [id]);
    
    if (loading) return <LoadingSpinner />;
    if (error) return <ErrorMessage message={error} />;
    
    return <CourseDetails course={course} />;
};

// Presentational Component (Dumb Component)
const CourseDetails = ({ course }) => {
    if (!course) return null;
    
    return (
        <Card>
            <CardMedia
                component="img"
                height="200"
                image={course.thumbnailUrl}
                alt={course.title}
            />
            <CardContent>
                <Typography variant="h4" gutterBottom>
                    {course.title}
                </Typography>
                <Typography variant="body1" color="text.secondary">
                    {course.description}
                </Typography>
                <Chip 
                    label={course.category.name} 
                    color="primary" 
                    variant="outlined" 
                />
            </CardContent>
        </Card>
    );
};
```

#### Custom Hooks for Logic Reuse

```jsx
// Custom hook for API calls
const useApi = (apiCall, dependencies = []) => {
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    
    useEffect(() => {
        let isMounted = true;
        
        const fetchData = async () => {
            try {
                setLoading(true);
                setError(null);
                const result = await apiCall();
                
                if (isMounted) {
                    setData(result);
                }
            } catch (err) {
                if (isMounted) {
                    setError(err.message);
                }
            } finally {
                if (isMounted) {
                    setLoading(false);
                }
            }
        };
        
        fetchData();
        
        return () => {
            isMounted = false;
        };
    }, dependencies);
    
    return { data, loading, error, refetch: () => fetchData() };
};

// Usage in components
const CourseList = () => {
    const { data: courses, loading, error } = useApi(
        () => CourseService.getAllCourses(),
        []
    );
    
    if (loading) return <LoadingSpinner />;
    if (error) return <ErrorMessage message={error} />;
    
    return (
        <Grid container spacing={2}>
            {courses.map(course => (
                <Grid item xs={12} sm={6} md={4} key={course.id}>
                    <CourseCard course={course} />
                </Grid>
            ))}
        </Grid>
    );
};
```

---

## State Management

### React Context for Global State

#### Authentication Context
```jsx
const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [isAuthenticated, setIsAuthenticated] = useState(false);
    
    useEffect(() => {
        const token = localStorage.getItem('accessToken');
        if (token) {
            validateToken(token);
        } else {
            setLoading(false);
        }
    }, []);
    
    const validateToken = async (token) => {
        try {
            const userData = await AuthService.validateToken(token);
            setUser(userData);
            setIsAuthenticated(true);
        } catch (error) {
            localStorage.removeItem('accessToken');
        } finally {
            setLoading(false);
        }
    };
    
    const login = async (credentials) => {
        try {
            const response = await AuthService.login(credentials);
            setUser(response.user);
            setIsAuthenticated(true);
            localStorage.setItem('accessToken', response.accessToken);
            return response;
        } catch (error) {
            throw error;
        }
    };
    
    const logout = () => {
        setUser(null);
        setIsAuthenticated(false);
        localStorage.removeItem('accessToken');
        AuthService.logout();
    };
    
    const value = {
        user,
        isAuthenticated,
        loading,
        login,
        logout
    };
    
    return (
        <AuthContext.Provider value={value}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error('useAuth must be used within an AuthProvider');
    }
    return context;
};
```

#### Notification Context
```jsx
const NotificationContext = createContext();

export const NotificationProvider = ({ children }) => {
    const [notifications, setNotifications] = useState([]);
    
    const addNotification = (message, severity = 'info', duration = 5000) => {
        const id = Date.now();
        const notification = { id, message, severity, duration };
        
        setNotifications(prev => [...prev, notification]);
        
        if (duration > 0) {
            setTimeout(() => {
                removeNotification(id);
            }, duration);
        }
    };
    
    const removeNotification = (id) => {
        setNotifications(prev => prev.filter(notif => notif.id !== id));
    };
    
    const showSuccess = (message) => addNotification(message, 'success');
    const showError = (message) => addNotification(message, 'error');
    const showWarning = (message) => addNotification(message, 'warning');
    const showInfo = (message) => addNotification(message, 'info');
    
    return (
        <NotificationContext.Provider value={{
            notifications,
            addNotification,
            removeNotification,
            showSuccess,
            showError,
            showWarning,
            showInfo
        }}>
            {children}
        </NotificationContext.Provider>
    );
};
```

### Local Component State Management

#### Complex State with useReducer
```jsx
// Test taking component with complex state
const testReducer = (state, action) => {
    switch (action.type) {
        case 'SET_TEST':
            return {
                ...state,
                test: action.payload,
                loading: false
            };
            
        case 'ANSWER_QUESTION':
            return {
                ...state,
                answers: {
                    ...state.answers,
                    [action.questionId]: action.answer
                }
            };
            
        case 'NAVIGATE_QUESTION':
            return {
                ...state,
                currentQuestion: action.questionIndex
            };
            
        case 'UPDATE_TIME':
            return {
                ...state,
                timeRemaining: action.timeRemaining
            };
            
        case 'SET_SUBMITTING':
            return {
                ...state,
                isSubmitting: action.isSubmitting
            };
            
        default:
            return state;
    }
};

const TestTaking = ({ testId }) => {
    const [state, dispatch] = useReducer(testReducer, {
        test: null,
        currentQuestion: 0,
        answers: {},
        timeRemaining: 0,
        loading: true,
        isSubmitting: false
    });
    
    const { showError, showSuccess } = useNotification();
    
    // Timer effect
    useEffect(() => {
        if (state.timeRemaining <= 0) return;
        
        const timer = setInterval(() => {
            dispatch({
                type: 'UPDATE_TIME',
                timeRemaining: state.timeRemaining - 1
            });
            
            if (state.timeRemaining <= 1) {
                handleSubmitTest();
            }
        }, 1000);
        
        return () => clearInterval(timer);
    }, [state.timeRemaining]);
    
    // Auto-save answers
    useEffect(() => {
        const saveAnswers = debounce(async () => {
            try {
                await TestService.saveAnswers(testId, state.answers);
            } catch (error) {
                console.error('Failed to save answers:', error);
            }
        }, 2000);
        
        if (Object.keys(state.answers).length > 0) {
            saveAnswers();
        }
    }, [state.answers, testId]);
    
    const handleAnswerQuestion = (questionId, answer) => {
        dispatch({
            type: 'ANSWER_QUESTION',
            questionId,
            answer
        });
    };
    
    const handleSubmitTest = async () => {
        try {
            dispatch({ type: 'SET_SUBMITTING', isSubmitting: true });
            
            const result = await TestService.submitTest(testId, state.answers);
            showSuccess('Test submitted successfully!');
            
            // Navigate to results page
            navigate(`/tests/${testId}/results`);
        } catch (error) {
            showError('Failed to submit test: ' + error.message);
        } finally {
            dispatch({ type: 'SET_SUBMITTING', isSubmitting: false });
        }
    };
    
    return (
        <TestTakingUI
            test={state.test}
            currentQuestion={state.currentQuestion}
            answers={state.answers}
            timeRemaining={state.timeRemaining}
            isSubmitting={state.isSubmitting}
            onAnswerQuestion={handleAnswerQuestion}
            onSubmitTest={handleSubmitTest}
        />
    );
};
```

---

## Routing Strategy

### Route Configuration
```jsx
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';

const AppRouter = () => {
    return (
        <BrowserRouter>
            <Routes>
                {/* Public routes */}
                <Route path="/login" element={<Login />} />
                <Route path="/register" element={<Register />} />
                <Route path="/forgot-password" element={<ForgotPassword />} />
                
                {/* Protected routes */}
                <Route path="/" element={<ProtectedRoute />}>
                    <Route index element={<Dashboard />} />
                    
                    {/* Course routes */}
                    <Route path="courses" element={<CourseList />} />
                    <Route path="courses/:id" element={<CourseDetails />} />
                    <Route path="courses/:id/enroll" element={<CourseEnrollment />} />
                    
                    {/* Test routes */}
                    <Route path="tests" element={<TestList />} />
                    <Route path="tests/:id/take" element={<TestTaking />} />
                    <Route path="tests/:id/results" element={<TestResults />} />
                    
                    {/* Profile routes */}
                    <Route path="profile" element={<Profile />}>
                        <Route index element={<ProfileInfo />} />
                        <Route path="security" element={<SecuritySettings />} />
                        <Route path="preferences" element={<Preferences />} />
                        <Route path="progress" element={<Progress />} />
                    </Route>
                    
                    {/* Instructor routes */}
                    <Route path="instructor" element={<InstructorRoute />}>
                        <Route index element={<InstructorDashboard />} />
                        <Route path="courses" element={<MyCourses />} />
                        <Route path="courses/new" element={<CreateCourse />} />
                        <Route path="courses/:id/edit" element={<EditCourse />} />
                        <Route path="tests" element={<MyTests />} />
                        <Route path="students" element={<MyStudents />} />
                    </Route>
                    
                    {/* Admin routes */}
                    <Route path="admin" element={<AdminRoute />}>
                        <Route index element={<AdminDashboard />} />
                        <Route path="users" element={<UserManagement />} />
                        <Route path="courses" element={<CourseManagement />} />
                        <Route path="categories" element={<CategoryManagement />} />
                        <Route path="analytics" element={<Analytics />} />
                        <Route path="settings" element={<SystemSettings />} />
                    </Route>
                </Route>
                
                {/* Catch-all route */}
                <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
        </BrowserRouter>
    );
};
```

### Protected Route Components
```jsx
const ProtectedRoute = () => {
    const { isAuthenticated, loading } = useAuth();
    
    if (loading) {
        return <LoadingSpinner />;
    }
    
    if (!isAuthenticated) {
        return <Navigate to="/login" replace />;
    }
    
    return <Layout><Outlet /></Layout>;
};

const AdminRoute = () => {
    const { user } = useAuth();
    
    if (user?.role !== 'ADMIN') {
        return <Navigate to="/" replace />;
    }
    
    return <Outlet />;
};

const InstructorRoute = () => {
    const { user } = useAuth();
    
    if (!['INSTRUCTOR', 'ADMIN'].includes(user?.role)) {
        return <Navigate to="/" replace />;
    }
    
    return <Outlet />;
};
```

---

## UI/UX Design System

### Theme Configuration
```jsx
import { createTheme, ThemeProvider } from '@mui/material/styles';

const theme = createTheme({
    palette: {
        primary: {
            main: '#1976d2',
            light: '#42a5f5',
            dark: '#1565c0',
        },
        secondary: {
            main: '#dc004e',
        },
        background: {
            default: '#f5f5f5',
            paper: '#ffffff',
        },
    },
    typography: {
        fontFamily: '"Roboto", "Helvetica", "Arial", sans-serif',
        h1: {
            fontSize: '2.5rem',
            fontWeight: 600,
        },
        h2: {
            fontSize: '2rem',
            fontWeight: 600,
        },
        h3: {
            fontSize: '1.75rem',
            fontWeight: 500,
        },
    },
    shape: {
        borderRadius: 8,
    },
    components: {
        MuiButton: {
            styleOverrides: {
                root: {
                    textTransform: 'none',
                    fontWeight: 500,
                },
            },
        },
        MuiCard: {
            styleOverrides: {
                root: {
                    boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
                },
            },
        },
    },
});

export default theme;
```

### Reusable UI Components
```jsx
// Custom Alert Component
const Alert = ({ severity, title, message, onClose }) => {
    return (
        <MuiAlert 
            severity={severity} 
            onClose={onClose}
            sx={{ mb: 2 }}
        >
            {title && <AlertTitle>{title}</AlertTitle>}
            {message}
        </MuiAlert>
    );
};

// Custom Data Table Component
const DataTable = ({ 
    columns, 
    data, 
    loading, 
    pagination, 
    onPageChange, 
    onRowClick 
}) => {
    return (
        <TableContainer component={Paper}>
            <Table>
                <TableHead>
                    <TableRow>
                        {columns.map((column) => (
                            <TableCell key={column.id}>
                                {column.label}
                            </TableCell>
                        ))}
                    </TableRow>
                </TableHead>
                <TableBody>
                    {loading ? (
                        <TableRow>
                            <TableCell colSpan={columns.length} align="center">
                                <CircularProgress />
                            </TableCell>
                        </TableRow>
                    ) : (
                        data.map((row, index) => (
                            <TableRow 
                                key={row.id || index}
                                onClick={() => onRowClick?.(row)}
                                sx={{ cursor: onRowClick ? 'pointer' : 'default' }}
                            >
                                {columns.map((column) => (
                                    <TableCell key={column.id}>
                                        {column.render 
                                            ? column.render(row[column.id], row)
                                            : row[column.id]
                                        }
                                    </TableCell>
                                ))}
                            </TableRow>
                        ))
                    )}
                </TableBody>
            </Table>
            {pagination && (
                <TablePagination
                    component="div"
                    count={pagination.total}
                    page={pagination.page}
                    onPageChange={onPageChange}
                    rowsPerPage={pagination.pageSize}
                />
            )}
        </TableContainer>
    );
};
```

---

## Performance Optimization

### Code Splitting and Lazy Loading
```jsx
import { lazy, Suspense } from 'react';

// Lazy load heavy components
const AdminPanel = lazy(() => import('./components/admin/AdminPanel'));
const Analytics = lazy(() => import('./components/admin/Analytics'));
const TestTaking = lazy(() => import('./components/tests/TestTaking'));

const App = () => {
    return (
        <ThemeProvider theme={theme}>
            <AuthProvider>
                <NotificationProvider>
                    <Suspense fallback={<LoadingSpinner />}>
                        <AppRouter />
                    </Suspense>
                </NotificationProvider>
            </AuthProvider>
        </ThemeProvider>
    );
};
```

### Memoization and Performance Hooks
```jsx
import { memo, useMemo, useCallback, useState } from 'react';

// Memoized component to prevent unnecessary re-renders
const CourseCard = memo(({ course, onEnroll, onFavorite }) => {
    const formattedPrice = useMemo(() => {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(course.price);
    }, [course.price]);
    
    const handleEnroll = useCallback(() => {
        onEnroll(course.id);
    }, [course.id, onEnroll]);
    
    const handleFavorite = useCallback(() => {
        onFavorite(course.id);
    }, [course.id, onFavorite]);
    
    return (
        <Card>
            <CardMedia
                component="img"
                height="140"
                image={course.thumbnailUrl}
                alt={course.title}
            />
            <CardContent>
                <Typography variant="h6" noWrap>
                    {course.title}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                    {formattedPrice}
                </Typography>
            </CardContent>
            <CardActions>
                <Button size="small" onClick={handleEnroll}>
                    Enroll
                </Button>
                <IconButton size="small" onClick={handleFavorite}>
                    <FavoriteIcon />
                </IconButton>
            </CardActions>
        </Card>
    );
});

// Optimized list component with virtualization for large datasets
const VirtualizedCourseList = ({ courses }) => {
    const [containerRef, setContainerRef] = useState(null);
    
    const itemSize = 200; // Height of each course card
    const overscan = 5; // Number of items to render outside visible area
    
    return (
        <div 
            ref={setContainerRef}
            style={{ height: '600px', width: '100%' }}
        >
            {containerRef && (
                <FixedSizeList
                    height={600}
                    itemCount={courses.length}
                    itemSize={itemSize}
                    overscanCount={overscan}
                >
                    {({ index, style }) => (
                        <div style={style}>
                            <CourseCard 
                                course={courses[index]}
                                onEnroll={handleEnroll}
                                onFavorite={handleFavorite}
                            />
                        </div>
                    )}
                </FixedSizeList>
            )}
        </div>
    );
};
```

### API Response Caching
```jsx
// Service Worker for caching API responses
const apiCache = new Map();

const cachedApiCall = async (url, options = {}) => {
    const cacheKey = `${url}:${JSON.stringify(options)}`;
    
    // Return cached response if available and not expired
    if (apiCache.has(cacheKey)) {
        const cached = apiCache.get(cacheKey);
        if (Date.now() - cached.timestamp < 5 * 60 * 1000) { // 5 minutes
            return cached.data;
        }
    }
    
    // Make API call
    const response = await api.get(url, options);
    
    // Cache the response
    apiCache.set(cacheKey, {
        data: response.data,
        timestamp: Date.now()
    });
    
    return response.data;
};

// React Query alternative for better caching
const useCourses = () => {
    return useQuery('courses', CourseService.getAllCourses, {
        staleTime: 5 * 60 * 1000, // 5 minutes
        cacheTime: 10 * 60 * 1000, // 10 minutes
    });
};
```

---

## Security Considerations

### Input Sanitization
```jsx
// Input validation and sanitization utilities
class InputValidator {
    static sanitizeHtml(input) {
        return DOMPurify.sanitize(input, {
            ALLOWED_TAGS: ['b', 'i', 'em', 'strong', 'p', 'br'],
            ALLOWED_ATTR: []
        });
    }
    
    static validateEmail(email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailRegex.test(email);
    }
    
    static validatePassword(password) {
        // At least 8 characters, 1 uppercase, 1 lowercase, 1 number, 1 special char
        const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
        return passwordRegex.test(password);
    }
    
    static sanitizeInput(input) {
        if (typeof input !== 'string') return input;
        
        return input
            .trim()
            .replace(/[<>]/g, '') // Remove angle brackets
            .replace(/javascript:/gi, '') // Remove javascript protocol
            .replace(/on\w+=/gi, ''); // Remove event handlers
    }
}
```

### XSS Prevention
```jsx
// Safe content rendering component
const SafeContent = ({ content, allowHtml = false }) => {
    if (!content) return null;
    
    if (allowHtml) {
        const sanitizedContent = InputValidator.sanitizeHtml(content);
        return (
            <div 
                dangerouslySetInnerHTML={{ 
                    __html: sanitizedContent 
                }} 
            />
        );
    }
    
    // Default: render as text (React escapes automatically)
    return <div>{content}</div>;
};

// Secure form component with validation
const SecureForm = ({ onSubmit, children }) => {
    const handleSubmit = (event) => {
        event.preventDefault();
        
        const formData = new FormData(event.target);
        const sanitizedData = {};
        
        for (const [key, value] of formData.entries()) {
            sanitizedData[key] = InputValidator.sanitizeInput(value);
        }
        
        onSubmit(sanitizedData);
    };
    
    return (
        <form onSubmit={handleSubmit} noValidate>
            {children}
        </form>
    );
};
```

### Secure Token Handling
```jsx
// Secure API service with automatic token handling
class ApiService {
    constructor() {
        this.api = axios.create({
            baseURL: process.env.REACT_APP_API_URL,
            timeout: 10000,
        });
        
        // Request interceptor to add auth token
        this.api.interceptors.request.use(
            (config) => {
                const token = this.getToken();
                if (token) {
                    config.headers.Authorization = `Bearer ${token}`;
                }
                return config;
            },
            (error) => Promise.reject(error)
        );
        
        // Response interceptor to handle token expiration
        this.api.interceptors.response.use(
            (response) => response,
            async (error) => {
                const original = error.config;
                
                if (error.response?.status === 401 && !original._retry) {
                    original._retry = true;
                    
                    try {
                        await this.refreshToken();
                        return this.api(original);
                    } catch (refreshError) {
                        this.logout();
                        window.location.href = '/login';
                    }
                }
                
                return Promise.reject(error);
            }
        );
    }
    
    getToken() {
        return sessionStorage.getItem('accessToken');
    }
    
    setToken(token) {
        sessionStorage.setItem('accessToken', token);
    }
    
    removeToken() {
        sessionStorage.removeItem('accessToken');
    }
    
    async refreshToken() {
        // Implementation depends on refresh token strategy
        const refreshToken = localStorage.getItem('refreshToken');
        if (!refreshToken) throw new Error('No refresh token');
        
        const response = await axios.post('/auth/refresh', {
            refreshToken
        });
        
        this.setToken(response.data.accessToken);
        return response.data.accessToken;
    }
    
    logout() {
        this.removeToken();
        localStorage.removeItem('refreshToken');
    }
}

export default new ApiService();
```

---

This frontend architecture document provides comprehensive guidance for developing and maintaining the EduBook React application with best practices for performance, security, and maintainability.