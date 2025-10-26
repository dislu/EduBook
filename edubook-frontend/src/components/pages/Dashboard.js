import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  Grid,
  Card,
  CardContent,
  Box,
  Paper,
  LinearProgress,
  Chip,
  Button,
  List,
  ListItem,
  ListItemText,
  Avatar,
} from '@mui/material';
import {
  School,
  Quiz,
  TrendingUp,
  Star,
  PlayArrow,
} from '@mui/icons-material';
import { Link } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { courseAPI, testResultAPI, userAPI } from '../../services/api';

const Dashboard = () => {
  const { user } = useAuth();
  const [loading, setLoading] = useState(true);
  const [userStats, setUserStats] = useState({
    totalCoursesEnrolled: 0,
    totalTestsTaken: 0,
    averageScore: 0,
  });
  const [recentResults, setRecentResults] = useState([]);
  const [enrolledCourses, setEnrolledCourses] = useState([]);

  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        if (user?.id) {
          // Fetch user profile with stats
          const profileRes = await userAPI.getProfile(user.id);
          setUserStats({
            totalCoursesEnrolled: profileRes.data.totalCoursesEnrolled || 0,
            totalTestsTaken: profileRes.data.totalTestsTaken || 0,
            averageScore: profileRes.data.averageScore || 0,
          });

          // Fetch recent test results
          try {
            const recentResultsRes = await testResultAPI.getRecentTestResults(user.id);
            setRecentResults(recentResultsRes.data.slice(0, 5));
          } catch (error) {
            console.log('No recent test results found');
            setRecentResults([]);
          }

          // Fetch enrolled courses
          try {
            const enrollmentsRes = await courseAPI.getEnrollmentsByUser(user.id);
            const coursesData = enrollmentsRes.data.map(enrollment => enrollment.course);
            setEnrolledCourses(coursesData.slice(0, 5));
          } catch (error) {
            console.log('No enrollments found');
            setEnrolledCourses([]);
          }
        }
      } catch (error) {
        console.error('Error fetching dashboard data:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchDashboardData();
  }, [user]);

  const statsCards = [
    {
      title: 'Courses Enrolled',
      value: userStats.totalCoursesEnrolled,
      icon: <School sx={{ fontSize: 40, color: 'primary.main' }} />,
      color: 'primary',
    },
    {
      title: 'Tests Taken',
      value: userStats.totalTestsTaken,
      icon: <Quiz sx={{ fontSize: 40, color: 'secondary.main' }} />,
      color: 'secondary',
    },
    {
      title: 'Average Score',
      value: `${Math.round(userStats.averageScore)}%`,
      icon: <TrendingUp sx={{ fontSize: 40, color: 'success.main' }} />,
      color: 'success',
    },
  ];

  if (loading) {
    return (
      <Container>
        <Box sx={{ mt: 4 }}>
          <LinearProgress />
          <Typography sx={{ mt: 2 }}>Loading dashboard...</Typography>
        </Box>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg">
      <Box sx={{ mb: 4 }}>
        <Typography variant="h4" gutterBottom>
          Welcome back, {user?.name}! 👋
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Here's your learning progress at a glance
        </Typography>
      </Box>

      {/* Statistics Cards */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        {statsCards.map((stat, index) => (
          <Grid item xs={12} md={4} key={index}>
            <Card elevation={2}>
              <CardContent>
                <Box sx={{ display: 'flex', alignItems: 'center', mb: 2 }}>
                  <Avatar
                    sx={{
                      bgcolor: `${stat.color}.light`,
                      mr: 2,
                      width: 60,
                      height: 60,
                    }}
                  >
                    {stat.icon}
                  </Avatar>
                  <Box>
                    <Typography variant="h4" fontWeight="bold">
                      {stat.value}
                    </Typography>
                    <Typography color="text.secondary">
                      {stat.title}
                    </Typography>
                  </Box>
                </Box>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>

      <Grid container spacing={3}>
        {/* Recent Test Results */}
        <Grid item xs={12} md={6}>
          <Paper elevation={2} sx={{ p: 3, height: '400px' }}>
            <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center' }}>
              <Quiz sx={{ mr: 1 }} />
              Recent Test Results
            </Typography>
            
            {recentResults.length > 0 ? (
              <List>
                {recentResults.map((result, index) => (
                  <ListItem key={index} divider={index < recentResults.length - 1}>
                    <ListItemText
                      primary={result.test?.title || 'Test'}
                      secondary={
                        <Box>
                          <Typography variant="body2" component="span">
                            Score: {Math.round(result.scorePercentage || 0)}%
                          </Typography>
                          <Chip
                            size="small"
                            label={result.passed ? 'Passed' : 'Failed'}
                            color={result.passed ? 'success' : 'error'}
                            sx={{ ml: 1 }}
                          />
                        </Box>
                      }
                    />
                  </ListItem>
                ))}
              </List>
            ) : (
              <Box sx={{ textAlign: 'center', py: 4 }}>
                <Quiz sx={{ fontSize: 60, color: 'text.disabled', mb: 2 }} />
                <Typography variant="body1" color="text.secondary">
                  No test results yet
                </Typography>
                <Button
                  variant="outlined"
                  component={Link}
                  to="/tests"
                  sx={{ mt: 2 }}
                >
                  Take Your First Test
                </Button>
              </Box>
            )}
          </Paper>
        </Grid>

        {/* Enrolled Courses */}
        <Grid item xs={12} md={6}>
          <Paper elevation={2} sx={{ p: 3, height: '400px' }}>
            <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center' }}>
              <School sx={{ mr: 1 }} />
              My Courses
            </Typography>
            
            {enrolledCourses.length > 0 ? (
              <List>
                {enrolledCourses.map((course, index) => (
                  <ListItem key={index} divider={index < enrolledCourses.length - 1}>
                    <ListItemText
                      primary={course.title}
                      secondary={
                        <Box>
                          <Typography variant="body2" component="span">
                            {course.category?.name || 'General'}
                          </Typography>
                          <Chip
                            size="small"
                            label={course.level || 'Beginner'}
                            sx={{ ml: 1 }}
                          />
                        </Box>
                      }
                    />
                    <Button
                      size="small"
                      startIcon={<PlayArrow />}
                      component={Link}
                      to={`/courses/${course.id}`}
                    >
                      Continue
                    </Button>
                  </ListItem>
                ))}
              </List>
            ) : (
              <Box sx={{ textAlign: 'center', py: 4 }}>
                <School sx={{ fontSize: 60, color: 'text.disabled', mb: 2 }} />
                <Typography variant="body1" color="text.secondary">
                  No enrolled courses yet
                </Typography>
                <Button
                  variant="outlined"
                  component={Link}
                  to="/courses"
                  sx={{ mt: 2 }}
                >
                  Browse Courses
                </Button>
              </Box>
            )}
          </Paper>
        </Grid>
      </Grid>

      {/* Quick Actions */}
      <Paper elevation={2} sx={{ p: 3, mt: 4 }}>
        <Typography variant="h6" gutterBottom>
          Quick Actions
        </Typography>
        <Grid container spacing={2}>
          <Grid item xs={12} sm={6} md={3}>
            <Button
              fullWidth
              variant="outlined"
              startIcon={<School />}
              component={Link}
              to="/courses"
              sx={{ py: 2 }}
            >
              Browse Courses
            </Button>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Button
              fullWidth
              variant="outlined"
              startIcon={<Quiz />}
              component={Link}
              to="/tests"
              sx={{ py: 2 }}
            >
              Take a Test
            </Button>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Button
              fullWidth
              variant="outlined"
              startIcon={<Star />}
              component={Link}
              to="/profile"
              sx={{ py: 2 }}
            >
              View Profile
            </Button>
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <Button
              fullWidth
              variant="outlined"
              startIcon={<TrendingUp />}
              sx={{ py: 2 }}
            >
              View Progress
            </Button>
          </Grid>
        </Grid>
      </Paper>
    </Container>
  );
};

export default Dashboard;