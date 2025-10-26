import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  Box,
  Button,
  Grid,
  Card,
  CardContent,
  CardActions,
  Paper,
  Avatar,
  Chip,
} from '@mui/material';
import {
  School,
  Quiz,
  People,
  TrendingUp,
  ArrowForward,
} from '@mui/icons-material';
import { Link } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { courseAPI, testAPI, userAPI } from '../../services/api';

const Home = () => {
  const { isAuthenticated, user } = useAuth();
  const [stats, setStats] = useState({
    totalCourses: 0,
    totalTests: 0,
    totalUsers: 0,
    activeUsers: 0,
  });
  const [recentCourses, setRecentCourses] = useState([]);
  const [popularTests, setPopularTests] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        // Fetch statistics
        const [coursesRes, testsRes, usersRes] = await Promise.all([
          courseAPI.getAllCourses(),
          testAPI.getPublishedTests(),
          userAPI.getUserStatistics(),
        ]);

        // Extract courses array from paginated response
        const coursesArray = coursesRes.data.courses || [];
        
        setStats({
          totalCourses: coursesArray.length,
          totalTests: testsRes.data.length,
          totalUsers: usersRes.data.totalUsers || 0,
          activeUsers: usersRes.data.activeUsers || 0,
        });

        // Fetch recent courses (limit to 3)
        const recentCoursesData = coursesArray.slice(0, 3);
        setRecentCourses(recentCoursesData);

        // Fetch popular tests (limit to 3)
        const popularTestsRes = await testAPI.getMostPopularTests();
        setPopularTests(popularTestsRes.data.slice(0, 3));

      } catch (error) {
        console.error('Error fetching home page data:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const features = [
    {
      icon: <School sx={{ fontSize: 40, color: 'primary.main' }} />,
      title: 'Comprehensive Courses',
      description: 'Access a wide variety of courses across different subjects and skill levels.',
    },
    {
      icon: <Quiz sx={{ fontSize: 40, color: 'primary.main' }} />,
      title: 'Interactive Tests',
      description: 'Test your knowledge with our comprehensive quiz system and track your progress.',
    },
    {
      icon: <People sx={{ fontSize: 40, color: 'primary.main' }} />,
      title: 'Expert Instructors',
      description: 'Learn from experienced instructors who are passionate about teaching.',
    },
    {
      icon: <TrendingUp sx={{ fontSize: 40, color: 'primary.main' }} />,
      title: 'Progress Tracking',
      description: 'Monitor your learning journey with detailed analytics and progress reports.',
    },
  ];

  const statsCards = [
    { title: 'Courses', value: stats.totalCourses, color: 'primary' },
    { title: 'Tests', value: stats.totalTests, color: 'secondary' },
    { title: 'Students', value: stats.totalUsers, color: 'success' },
    { title: 'Active Users', value: stats.activeUsers, color: 'info' },
  ];

  if (loading) {
    return (
      <Container>
        <Typography>Loading...</Typography>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg">
      {/* Hero Section */}
      <Box sx={{ textAlign: 'center', py: 8 }}>
        <Typography variant="h2" component="h1" gutterBottom fontWeight="bold">
          Welcome to EduBook
        </Typography>
        <Typography variant="h5" color="text.secondary" paragraph>
          Your comprehensive learning platform for courses, tests, and skill development
        </Typography>
        
        {isAuthenticated() ? (
          <Box sx={{ mt: 4 }}>
            <Typography variant="h6" gutterBottom>
              Welcome back, {user?.name}!
            </Typography>
            <Box sx={{ display: 'flex', gap: 2, justifyContent: 'center', mt: 3 }}>
              <Button
                variant="contained"
                size="large"
                component={Link}
                to="/dashboard"
                endIcon={<ArrowForward />}
              >
                Go to Dashboard
              </Button>
              <Button
                variant="outlined"
                size="large"
                component={Link}
                to="/courses"
              >
                Browse Courses
              </Button>
            </Box>
          </Box>
        ) : (
          <Box sx={{ mt: 4, display: 'flex', gap: 2, justifyContent: 'center' }}>
            <Button
              variant="contained"
              size="large"
              component={Link}
              to="/register"
              endIcon={<ArrowForward />}
            >
              Get Started
            </Button>
            <Button
              variant="outlined"
              size="large"
              component={Link}
              to="/courses"
            >
              Explore Courses
            </Button>
          </Box>
        )}
      </Box>

      {/* Statistics */}
      <Box sx={{ mb: 8 }}>
        <Typography variant="h4" textAlign="center" gutterBottom>
          Platform Statistics
        </Typography>
        <Grid container spacing={3} sx={{ mt: 2 }}>
          {statsCards.map((stat, index) => (
            <Grid item xs={6} md={3} key={index}>
              <Paper
                elevation={2}
                sx={{
                  p: 3,
                  textAlign: 'center',
                  background: `linear-gradient(135deg, ${
                    stat.color === 'primary' ? '#1976d2' :
                    stat.color === 'secondary' ? '#dc004e' :
                    stat.color === 'success' ? '#2e7d32' : '#0288d1'
                  }, ${
                    stat.color === 'primary' ? '#42a5f5' :
                    stat.color === 'secondary' ? '#f06292' :
                    stat.color === 'success' ? '#66bb6a' : '#4fc3f7'
                  })`,
                  color: 'white',
                }}
              >
                <Typography variant="h3" fontWeight="bold">
                  {stat.value}
                </Typography>
                <Typography variant="h6">
                  {stat.title}
                </Typography>
              </Paper>
            </Grid>
          ))}
        </Grid>
      </Box>

      {/* Features */}
      <Box sx={{ mb: 8 }}>
        <Typography variant="h4" textAlign="center" gutterBottom>
          Why Choose EduBook?
        </Typography>
        <Grid container spacing={4} sx={{ mt: 2 }}>
          {features.map((feature, index) => (
            <Grid item xs={12} md={6} key={index}>
              <Card elevation={2} sx={{ height: '100%', p: 2 }}>
                <CardContent sx={{ textAlign: 'center' }}>
                  <Avatar
                    sx={{
                      bgcolor: 'background.paper',
                      width: 80,
                      height: 80,
                      mx: 'auto',
                      mb: 2,
                    }}
                  >
                    {feature.icon}
                  </Avatar>
                  <Typography variant="h5" gutterBottom>
                    {feature.title}
                  </Typography>
                  <Typography color="text.secondary">
                    {feature.description}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      </Box>

      {/* Recent Courses */}
      {recentCourses.length > 0 && (
        <Box sx={{ mb: 8 }}>
          <Typography variant="h4" gutterBottom>
            Featured Courses
          </Typography>
          <Grid container spacing={3} sx={{ mt: 2 }}>
            {recentCourses.map((course) => (
              <Grid item xs={12} md={4} key={course.id}>
                <Card elevation={2}>
                  <CardContent>
                    <Typography variant="h6" gutterBottom>
                      {course.title}
                    </Typography>
                    <Typography color="text.secondary" paragraph>
                      {course.description?.substring(0, 100)}...
                    </Typography>
                    <Box sx={{ display: 'flex', gap: 1, mb: 2 }}>
                      <Chip
                        label={course.level || 'Beginner'}
                        size="small"
                        color="primary"
                      />
                      {course.price > 0 ? (
                        <Chip label={`$${course.price}`} size="small" />
                      ) : (
                        <Chip label="Free" size="small" color="success" />
                      )}
                    </Box>
                  </CardContent>
                  <CardActions>
                    <Button
                      size="small"
                      component={Link}
                      to={`/courses/${course.id}`}
                    >
                      Learn More
                    </Button>
                  </CardActions>
                </Card>
              </Grid>
            ))}
          </Grid>
          <Box sx={{ textAlign: 'center', mt: 4 }}>
            <Button
              variant="outlined"
              component={Link}
              to="/courses"
              endIcon={<ArrowForward />}
            >
              View All Courses
            </Button>
          </Box>
        </Box>
      )}

      {/* Popular Tests */}
      {popularTests.length > 0 && (
        <Box sx={{ mb: 8 }}>
          <Typography variant="h4" gutterBottom>
            Popular Tests
          </Typography>
          <Grid container spacing={3} sx={{ mt: 2 }}>
            {popularTests.map((test) => (
              <Grid item xs={12} md={4} key={test.id}>
                <Card elevation={2}>
                  <CardContent>
                    <Typography variant="h6" gutterBottom>
                      {test.title}
                    </Typography>
                    <Typography color="text.secondary" paragraph>
                      {test.description?.substring(0, 100)}...
                    </Typography>
                    <Box sx={{ display: 'flex', gap: 1, mb: 2 }}>
                      <Chip
                        label={test.difficulty || 'Medium'}
                        size="small"
                        color="secondary"
                      />
                      <Chip
                        label={`${test.timeLimit || 30} min`}
                        size="small"
                      />
                    </Box>
                  </CardContent>
                  <CardActions>
                    <Button
                      size="small"
                      component={Link}
                      to={`/tests/${test.id}`}
                    >
                      Take Test
                    </Button>
                  </CardActions>
                </Card>
              </Grid>
            ))}
          </Grid>
          <Box sx={{ textAlign: 'center', mt: 4 }}>
            <Button
              variant="outlined"
              component={Link}
              to="/tests"
              endIcon={<ArrowForward />}
            >
              View All Tests
            </Button>
          </Box>
        </Box>
      )}
    </Container>
  );
};

export default Home;