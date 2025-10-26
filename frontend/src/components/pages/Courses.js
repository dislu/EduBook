import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  Grid,
  Card,
  CardContent,
  CardActions,
  Button,
  Box,
  TextField,
  InputAdornment,
  Chip,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  CircularProgress,
  Alert,
  Paper,
} from '@mui/material';
import {
  Search,
  School,
  Person,
  AccessTime,
  AttachMoney,
} from '@mui/icons-material';
import { Link } from 'react-router-dom';
import { courseAPI, categoryAPI } from '../../services/api';
import { useAuth } from '../../contexts/AuthContext';

const Courses = () => {
  const { isAuthenticated } = useAuth();
  const [courses, setCourses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('');
  const [filteredCourses, setFilteredCourses] = useState([]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [coursesRes, categoriesRes] = await Promise.all([
          courseAPI.getAllCourses(),
          categoryAPI.getAllCategories(),
        ]);

        // Extract courses array from paginated response
        const coursesArray = coursesRes.data.courses || [];
        console.log('📚 Courses API response:', coursesRes.data);
        console.log('📚 Extracted courses array:', coursesArray);
        console.log('📚 Is array?:', Array.isArray(coursesArray));
        
        setCourses(coursesArray);
        setCategories(categoriesRes.data);
        setFilteredCourses(coursesArray);
      } catch (err) {
        setError('Failed to load courses. Please try again later.');
        console.error('Error fetching courses:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  useEffect(() => {
    // Ensure courses is an array before filtering
    if (!Array.isArray(courses)) {
      console.warn('⚠️ Courses is not an array:', courses);
      setFilteredCourses([]);
      return;
    }

    let filtered = courses;

    if (searchTerm) {
      filtered = filtered.filter(course =>
        course.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        course.description.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    if (selectedCategory) {
      filtered = filtered.filter(course => course.category?.id === parseInt(selectedCategory));
    }

    setFilteredCourses(filtered);
  }, [courses, searchTerm, selectedCategory]);

  const handleEnroll = async (courseId) => {
    // Placeholder for enrollment logic
    console.log('Enroll in course:', courseId);
  };

  if (loading) {
    return (
      <Container>
        <Box sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
          <CircularProgress />
        </Box>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg">
      <Box sx={{ mb: 4 }}>
        <Typography variant="h4" gutterBottom>
          Discover Courses
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Explore our comprehensive catalog of courses across various subjects
        </Typography>
      </Box>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {/* Search and Filter Section */}
      <Paper elevation={2} sx={{ p: 3, mb: 4 }}>
        <Grid container spacing={3} alignItems="center">
          <Grid item xs={12} md={6}>
            <TextField
              fullWidth
              placeholder="Search courses..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              InputProps={{
                startAdornment: (
                  <InputAdornment position="start">
                    <Search />
                  </InputAdornment>
                ),
              }}
            />
          </Grid>
          <Grid item xs={12} md={4}>
            <FormControl fullWidth>
              <InputLabel>Category</InputLabel>
              <Select
                value={selectedCategory}
                onChange={(e) => setSelectedCategory(e.target.value)}
                label="Category"
              >
                <MenuItem value="">All Categories</MenuItem>
                {categories.map((category) => (
                  <MenuItem key={category.id} value={category.id}>
                    {category.name}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={12} md={2}>
            <Button
              fullWidth
              variant="outlined"
              onClick={() => {
                setSearchTerm('');
                setSelectedCategory('');
              }}
            >
              Clear
            </Button>
          </Grid>
        </Grid>
      </Paper>

      {/* Results Count */}
      <Box sx={{ mb: 3 }}>
        <Typography variant="h6">
          {filteredCourses.length} {filteredCourses.length === 1 ? 'Course' : 'Courses'} Found
        </Typography>
      </Box>

      {/* Courses Grid */}
      {!Array.isArray(filteredCourses) || filteredCourses.length === 0 ? (
        <Box sx={{ textAlign: 'center', py: 8 }}>
          <School sx={{ fontSize: 80, color: 'text.disabled', mb: 2 }} />
          <Typography variant="h6" gutterBottom>
            {!Array.isArray(filteredCourses) ? 'Error loading courses' : 'No courses found'}
          </Typography>
          <Typography variant="body2" color="text.secondary">
            {!Array.isArray(filteredCourses) 
              ? 'Please refresh the page or contact support' 
              : 'Try adjusting your search criteria or browse all courses'
            }
          </Typography>
        </Box>
      ) : (
        <Grid container spacing={3}>
          {filteredCourses.map((course) => (
            <Grid item xs={12} sm={6} md={4} key={course.id}>
              <Card
                elevation={2}
                sx={{
                  height: '100%',
                  display: 'flex',
                  flexDirection: 'column',
                  transition: 'transform 0.2s',
                  '&:hover': {
                    transform: 'translateY(-4px)',
                  },
                }}
              >
                <CardContent sx={{ flexGrow: 1 }}>
                  <Typography variant="h6" gutterBottom>
                    {course.title}
                  </Typography>
                  
                  <Typography
                    variant="body2"
                    color="text.secondary"
                    paragraph
                    sx={{
                      overflow: 'hidden',
                      textOverflow: 'ellipsis',
                      display: '-webkit-box',
                      WebkitLineClamp: 3,
                      WebkitBoxOrient: 'vertical',
                    }}
                  >
                    {course.description}
                  </Typography>

                  <Box sx={{ display: 'flex', gap: 1, mb: 2, flexWrap: 'wrap' }}>
                    {course.category && (
                      <Chip
                        size="small"
                        label={course.category.name}
                        color="primary"
                        variant="outlined"
                      />
                    )}
                    <Chip
                      size="small"
                      label={course.level || 'Beginner'}
                      color="secondary"
                      variant="outlined"
                    />
                  </Box>

                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 2 }}>
                    {course.instructor && (
                      <Box sx={{ display: 'flex', alignItems: 'center' }}>
                        <Person sx={{ fontSize: 16, mr: 0.5 }} />
                        <Typography variant="caption">
                          {course.instructor.name}
                        </Typography>
                      </Box>
                    )}
                    
                    {course.duration && (
                      <Box sx={{ display: 'flex', alignItems: 'center' }}>
                        <AccessTime sx={{ fontSize: 16, mr: 0.5 }} />
                        <Typography variant="caption">
                          {course.duration} hours
                        </Typography>
                      </Box>
                    )}
                  </Box>

                  <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <Box sx={{ display: 'flex', alignItems: 'center' }}>
                      <AttachMoney sx={{ fontSize: 20 }} />
                      <Typography variant="h6" color="primary">
                        {course.price > 0 ? `$${course.price}` : 'Free'}
                      </Typography>
                    </Box>
                  </Box>
                </CardContent>

                <CardActions sx={{ p: 2, pt: 0 }}>
                  <Button
                    fullWidth
                    variant="outlined"
                    component={Link}
                    to={`/courses/${course.id}`}
                  >
                    View Details
                  </Button>
                  {isAuthenticated() && (
                    <Button
                      fullWidth
                      variant="contained"
                      onClick={() => handleEnroll(course.id)}
                      sx={{ ml: 1 }}
                    >
                      Enroll Now
                    </Button>
                  )}
                </CardActions>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}

      {/* Call to Action for Non-authenticated Users */}
      {!isAuthenticated() && (
        <Box sx={{ textAlign: 'center', mt: 6, p: 4, bgcolor: 'background.paper', borderRadius: 2 }}>
          <Typography variant="h6" gutterBottom>
            Ready to Start Learning?
          </Typography>
          <Typography variant="body2" color="text.secondary" paragraph>
            Create an account to enroll in courses and track your progress
          </Typography>
          <Box sx={{ display: 'flex', gap: 2, justifyContent: 'center' }}>
            <Button variant="contained" component={Link} to="/register">
              Sign Up Free
            </Button>
            <Button variant="outlined" component={Link} to="/login">
              Sign In
            </Button>
          </Box>
        </Box>
      )}
    </Container>
  );
};

export default Courses;