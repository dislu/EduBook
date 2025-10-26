import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  Paper,
  Box,
  Grid,
  Card,
  CardContent,
  Tab,
  Tabs,
  Button,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Chip,
  IconButton,
  Alert,
  CircularProgress,
} from '@mui/material';
import {
  Dashboard as DashboardIcon,
  School as SchoolIcon,
  Quiz as QuizIcon,
  People as PeopleIcon,
  Category as CategoryIcon,
  Add as AddIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
  Visibility as ViewIcon,
  TrendingUp as TrendingUpIcon,
} from '@mui/icons-material';
import { useAuth } from '../../contexts/AuthContext';
import api from '../../services/api';

const AdminPanel = () => {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  
  // Stats
  const [stats, setStats] = useState({
    totalUsers: 0,
    totalCourses: 0,
    totalTests: 0,
    totalCategories: 0,
  });

  // Data lists
  const [users, setUsers] = useState([]);
  const [courses, setCourses] = useState([]);
  const [tests, setTests] = useState([]);
  const [categories, setCategories] = useState([]);

  // Dialog states
  const [courseDialogOpen, setCourseDialogOpen] = useState(false);
  const [testDialogOpen, setTestDialogOpen] = useState(false);
  const [categoryDialogOpen, setCategoryDialogOpen] = useState(false);
  const [editingItem, setEditingItem] = useState(null);

  // Form data
  const [courseForm, setCourseForm] = useState({
    title: '',
    description: '',
    shortDescription: '',
    price: 0,
    duration: 0,
    level: 'BEGINNER',
    categoryId: '',
    published: false,
  });

  const [testForm, setTestForm] = useState({
    title: '',
    description: '',
    difficulty: 'MEDIUM',
    timeLimit: 60,
    totalMarks: 100,
    passingMarks: 60,
    categoryId: '',
    published: false,
  });

  const [categoryForm, setCategoryForm] = useState({
    name: '',
    description: '',
    icon: '',
  });

  useEffect(() => {
    // Check if user has admin role
    if (user?.role !== 'ADMIN') {
      setError('Access denied. Admin privileges required.');
      return;
    }
    
    fetchStats();
    fetchData();
  }, [user]);

  const fetchStats = async () => {
    try {
      const response = await api.get('/admin/stats');
      setStats(response.data);
    } catch (error) {
      console.error('Error fetching stats:', error);
    }
  };

  const fetchData = async () => {
    try {
      console.log('🔄 Starting fetchData...');
      setLoading(true);
      const [usersRes, coursesRes, testsRes, categoriesRes] = await Promise.all([
        api.get('/admin/users'),
        api.get('/courses/admin/all'),
        api.get('/tests'),
        api.get('/categories'),
      ]);
      
      console.log('✅ All API calls completed');
      setUsers(usersRes.data);
      console.log('📚 Courses API response:', coursesRes.data);
      console.log('📚 Courses array type:', Array.isArray(coursesRes.data));
      console.log('📚 Courses length:', coursesRes.data?.length);
      console.log('📚 First course:', coursesRes.data?.[0]);
      setCourses(coursesRes.data);
      setTests(testsRes.data);
      setCategories(categoriesRes.data);
      console.log('✅ State updated successfully');
    } catch (error) {
      setError('Failed to load data');
      console.error('❌ Error fetching data:', error);
      console.error('❌ Error details:', error.response?.data);
    } finally {
      setLoading(false);
      console.log('🏁 fetchData completed, loading set to false');
    }
  };

  const handleTabChange = (event, newValue) => {
    setActiveTab(newValue);
    setError('');
    setSuccess('');
  };

  const handleCreateCourse = async () => {
    try {
      setLoading(true);
      
      if (editingItem) {
        await api.put(`/courses/${editingItem.id}`, courseForm);
        setSuccess('Course updated successfully!');
      } else {
        await api.post('/courses', courseForm);
        setSuccess('Course created successfully!');
      }
      
      setCourseDialogOpen(false);
      setEditingItem(null);
      setCourseForm({
        title: '',
        description: '',
        shortDescription: '',
        price: 0,
        duration: 0,
        level: 'BEGINNER',
        categoryId: '',
        published: false,
      });
      fetchData();
    } catch (error) {
      setError('Failed to save course');
      console.error('Error saving course:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateTest = async () => {
    try {
      setLoading(true);
      
      if (editingItem) {
        await api.put(`/tests/${editingItem.id}`, testForm);
        setSuccess('Test updated successfully!');
      } else {
        await api.post('/tests', testForm);
        setSuccess('Test created successfully!');
      }
      
      setTestDialogOpen(false);
      setEditingItem(null);
      setTestForm({
        title: '',
        description: '',
        difficulty: 'MEDIUM',
        timeLimit: 60,
        totalMarks: 100,
        passingMarks: 60,
        categoryId: '',
        published: false,
      });
      fetchData();
    } catch (error) {
      setError('Failed to save test');
      console.error('Error saving test:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateCategory = async () => {
    try {
      setLoading(true);
      
      if (editingItem) {
        await api.put(`/categories/${editingItem.id}`, categoryForm);
        setSuccess('Category updated successfully!');
      } else {
        await api.post('/categories', categoryForm);
        setSuccess('Category created successfully!');
      }
      
      setCategoryDialogOpen(false);
      setEditingItem(null);
      setCategoryForm({
        name: '',
        description: '',
        icon: '',
      });
      fetchData();
    } catch (error) {
      setError('Failed to save category');
      console.error('Error saving category:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (type, item) => {
    setEditingItem(item);
    
    if (type === 'course') {
      setCourseForm({
        title: item.title || '',
        description: item.description || '',
        shortDescription: item.shortDescription || '',
        price: item.price || 0,
        duration: item.duration || 0,
        level: item.level || 'BEGINNER',
        categoryId: item.category?.id || '',
        published: item.published || false,
      });
      setCourseDialogOpen(true);
    } else if (type === 'test') {
      setTestForm({
        title: item.title || '',
        description: item.description || '',
        difficulty: item.difficulty || 'MEDIUM',
        timeLimit: item.timeLimit || 60,
        totalMarks: item.totalMarks || 100,
        passingMarks: item.passingMarks || 60,
        categoryId: item.category?.id || '',
        published: item.published || false,
      });
      setTestDialogOpen(true);
    } else if (type === 'category') {
      setCategoryForm({
        name: item.name || '',
        description: item.description || '',
        icon: item.icon || '',
      });
      setCategoryDialogOpen(true);
    }
  };

  const handleDelete = async (type, id) => {
    if (!window.confirm('Are you sure you want to delete this item?')) return;
    
    try {
      setLoading(true);
      await api.delete(`/${type}s/${id}`);
      setSuccess(`${type} deleted successfully!`);
      fetchData();
    } catch (error) {
      setError(`Failed to delete ${type}`);
      console.error(`Error deleting ${type}:`, error);
    } finally {
      setLoading(false);
    }
  };

  const TabPanel = ({ children, value, index }) => (
    <div hidden={value !== index}>
      {value === index && <Box sx={{ py: 3 }}>{children}</Box>}
    </div>
  );

  if (user?.role !== 'ADMIN') {
    return (
      <Container maxWidth="lg" sx={{ mt: 4 }}>
        <Alert severity="error">
          Access denied. You need administrator privileges to access this page.
        </Alert>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
      <Box sx={{ mb: 4 }}>
        <Typography variant="h4" component="h1" gutterBottom>
          Admin Panel
        </Typography>
        <Typography variant="body1" color="text.secondary">
          Manage courses, tests, categories, and users
        </Typography>
      </Box>

      {success && (
        <Alert severity="success" sx={{ mb: 3 }} onClose={() => setSuccess('')}>
          {success}
        </Alert>
      )}

      {error && (
        <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError('')}>
          {error}
        </Alert>
      )}

      <Paper elevation={3}>
        <Tabs
          value={activeTab}
          onChange={handleTabChange}
          variant="scrollable"
          scrollButtons="auto"
          sx={{ borderBottom: 1, borderColor: 'divider' }}
        >
          <Tab icon={<DashboardIcon />} label="Dashboard" />
          <Tab icon={<SchoolIcon />} label="Courses" />
          <Tab icon={<QuizIcon />} label="Tests" />
          <Tab icon={<CategoryIcon />} label="Categories" />
          <Tab icon={<PeopleIcon />} label="Users" />
        </Tabs>

        {/* Dashboard Tab */}
        <TabPanel value={activeTab} index={0}>
          <Box sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>
              System Overview
            </Typography>
            
            <Grid container spacing={3}>
              <Grid item xs={12} sm={6} md={3}>
                <Card>
                  <CardContent sx={{ textAlign: 'center' }}>
                    <PeopleIcon sx={{ fontSize: 40, color: 'primary.main', mb: 1 }} />
                    <Typography variant="h4">{stats.totalUsers}</Typography>
                    <Typography variant="body2" color="text.secondary">
                      Total Users
                    </Typography>
                  </CardContent>
                </Card>
              </Grid>

              <Grid item xs={12} sm={6} md={3}>
                <Card>
                  <CardContent sx={{ textAlign: 'center' }}>
                    <SchoolIcon sx={{ fontSize: 40, color: 'success.main', mb: 1 }} />
                    <Typography variant="h4">{stats.totalCourses}</Typography>
                    <Typography variant="body2" color="text.secondary">
                      Total Courses
                    </Typography>
                  </CardContent>
                </Card>
              </Grid>

              <Grid item xs={12} sm={6} md={3}>
                <Card>
                  <CardContent sx={{ textAlign: 'center' }}>
                    <QuizIcon sx={{ fontSize: 40, color: 'warning.main', mb: 1 }} />
                    <Typography variant="h4">{stats.totalTests}</Typography>
                    <Typography variant="body2" color="text.secondary">
                      Total Tests
                    </Typography>
                  </CardContent>
                </Card>
              </Grid>

              <Grid item xs={12} sm={6} md={3}>
                <Card>
                  <CardContent sx={{ textAlign: 'center' }}>
                    <CategoryIcon sx={{ fontSize: 40, color: 'error.main', mb: 1 }} />
                    <Typography variant="h4">{stats.totalCategories}</Typography>
                    <Typography variant="body2" color="text.secondary">
                      Categories
                    </Typography>
                  </CardContent>
                </Card>
              </Grid>
            </Grid>
          </Box>
        </TabPanel>

        {/* Courses Tab */}
        <TabPanel value={activeTab} index={1}>
          <Box sx={{ p: 3 }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 3 }}>
              <Typography variant="h6">
                Manage Courses 
                <Typography component="span" variant="caption" color="text.secondary">
                  (Loading: {loading ? 'Yes' : 'No'}, Count: {courses?.length || 0}, Type: {Array.isArray(courses) ? 'Array' : typeof courses})
                </Typography>
              </Typography>
              <Button
                variant="contained"
                startIcon={<AddIcon />}
                onClick={() => {
                  setEditingItem(null);
                  setCourseDialogOpen(true);
                }}
              >
                Add Course
              </Button>
            </Box>

            <TableContainer component={Paper}>
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Title</TableCell>
                    <TableCell>Category</TableCell>
                    <TableCell>Level</TableCell>
                    <TableCell>Price</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell>Actions</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {loading ? (
                    <TableRow>
                      <TableCell colSpan={6} sx={{ textAlign: 'center', py: 4 }}>
                        <CircularProgress />
                      </TableCell>
                    </TableRow>
                  ) : courses.length === 0 ? (
                    <TableRow>
                      <TableCell colSpan={6} sx={{ textAlign: 'center', py: 4 }}>
                        No courses found
                      </TableCell>
                    </TableRow>
                  ) : (
                    courses.map((course) => (
                      <TableRow key={course.id}>
                      <TableCell>{course.title}</TableCell>
                      <TableCell>{course.category?.name || 'N/A'}</TableCell>
                      <TableCell>{course.level}</TableCell>
                      <TableCell>${course.price}</TableCell>
                      <TableCell>
                        <Chip
                          label={course.published ? 'Published' : 'Draft'}
                          color={course.published ? 'success' : 'default'}
                          size="small"
                        />
                      </TableCell>
                      <TableCell>
                        <IconButton onClick={() => handleEdit('course', course)}>
                          <EditIcon />
                        </IconButton>
                        <IconButton onClick={() => handleDelete('course', course.id)}>
                          <DeleteIcon />
                        </IconButton>
                      </TableCell>
                    </TableRow>
                    ))
                  )}
                </TableBody>
              </Table>
            </TableContainer>
          </Box>
        </TabPanel>

        {/* Tests Tab */}
        <TabPanel value={activeTab} index={2}>
          <Box sx={{ p: 3 }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 3 }}>
              <Typography variant="h6">Manage Tests</Typography>
              <Button
                variant="contained"
                startIcon={<AddIcon />}
                onClick={() => {
                  setEditingItem(null);
                  setTestDialogOpen(true);
                }}
              >
                Add Test
              </Button>
            </Box>

            <TableContainer component={Paper}>
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Title</TableCell>
                    <TableCell>Category</TableCell>
                    <TableCell>Difficulty</TableCell>
                    <TableCell>Time Limit</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell>Actions</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {tests.map((test) => (
                    <TableRow key={test.id}>
                      <TableCell>{test.title}</TableCell>
                      <TableCell>{test.category?.name || 'N/A'}</TableCell>
                      <TableCell>
                        <Chip
                          label={test.difficulty}
                          color={
                            test.difficulty === 'EASY' ? 'success' :
                            test.difficulty === 'MEDIUM' ? 'warning' : 'error'
                          }
                          size="small"
                        />
                      </TableCell>
                      <TableCell>{test.timeLimit} min</TableCell>
                      <TableCell>
                        <Chip
                          label={test.published ? 'Published' : 'Draft'}
                          color={test.published ? 'success' : 'default'}
                          size="small"
                        />
                      </TableCell>
                      <TableCell>
                        <IconButton onClick={() => handleEdit('test', test)}>
                          <EditIcon />
                        </IconButton>
                        <IconButton onClick={() => handleDelete('test', test.id)}>
                          <DeleteIcon />
                        </IconButton>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          </Box>
        </TabPanel>

        {/* Categories Tab */}
        <TabPanel value={activeTab} index={3}>
          <Box sx={{ p: 3 }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 3 }}>
              <Typography variant="h6">Manage Categories</Typography>
              <Button
                variant="contained"
                startIcon={<AddIcon />}
                onClick={() => {
                  setEditingItem(null);
                  setCategoryDialogOpen(true);
                }}
              >
                Add Category
              </Button>
            </Box>

            <Grid container spacing={2}>
              {categories.map((category) => (
                <Grid item xs={12} sm={6} md={4} key={category.id}>
                  <Card>
                    <CardContent>
                      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                        <Box>
                          <Typography variant="h6">{category.name}</Typography>
                          <Typography variant="body2" color="text.secondary">
                            {category.description}
                          </Typography>
                        </Box>
                        <Box>
                          <IconButton onClick={() => handleEdit('category', category)}>
                            <EditIcon />
                          </IconButton>
                          <IconButton onClick={() => handleDelete('category', category.id)}>
                            <DeleteIcon />
                          </IconButton>
                        </Box>
                      </Box>
                    </CardContent>
                  </Card>
                </Grid>
              ))}
            </Grid>
          </Box>
        </TabPanel>

        {/* Users Tab */}
        <TabPanel value={activeTab} index={4}>
          <Box sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>
              User Management
            </Typography>

            <TableContainer component={Paper}>
              <Table>
                <TableHead>
                  <TableRow>
                    <TableCell>Name</TableCell>
                    <TableCell>Email</TableCell>
                    <TableCell>Role</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell>Last Login</TableCell>
                    <TableCell>Actions</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {users.map((user) => (
                    <TableRow key={user.id}>
                      <TableCell>{user.name}</TableCell>
                      <TableCell>{user.email}</TableCell>
                      <TableCell>
                        <Chip
                          label={user.role}
                          color={user.role === 'ADMIN' ? 'error' : 'primary'}
                          size="small"
                        />
                      </TableCell>
                      <TableCell>
                        <Chip
                          label={user.enabled ? 'Active' : 'Inactive'}
                          color={user.enabled ? 'success' : 'default'}
                          size="small"
                        />
                      </TableCell>
                      <TableCell>
                        {user.lastLogin ? new Date(user.lastLogin).toLocaleDateString() : 'Never'}
                      </TableCell>
                      <TableCell>
                        <IconButton>
                          <ViewIcon />
                        </IconButton>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          </Box>
        </TabPanel>
      </Paper>

      {/* Course Dialog */}
      <Dialog open={courseDialogOpen} onClose={() => setCourseDialogOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle>{editingItem ? 'Edit Course' : 'Add New Course'}</DialogTitle>
        <DialogContent>
          <Box sx={{ pt: 2 }}>
            <Grid container spacing={2}>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Title"
                  value={courseForm.title}
                  onChange={(e) => setCourseForm(prev => ({ ...prev, title: e.target.value }))}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <FormControl fullWidth>
                  <InputLabel>Category</InputLabel>
                  <Select
                    value={courseForm.categoryId}
                    label="Category"
                    onChange={(e) => setCourseForm(prev => ({ ...prev, categoryId: e.target.value }))}
                  >
                    {categories.map((category) => (
                      <MenuItem key={category.id} value={category.id}>
                        {category.name}
                      </MenuItem>
                    ))}
                  </Select>
                </FormControl>
              </Grid>
              <Grid item xs={12} sm={6}>
                <FormControl fullWidth>
                  <InputLabel>Level</InputLabel>
                  <Select
                    value={courseForm.level}
                    label="Level"
                    onChange={(e) => setCourseForm(prev => ({ ...prev, level: e.target.value }))}
                  >
                    <MenuItem value="BEGINNER">Beginner</MenuItem>
                    <MenuItem value="INTERMEDIATE">Intermediate</MenuItem>
                    <MenuItem value="ADVANCED">Advanced</MenuItem>
                  </Select>
                </FormControl>
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Price"
                  type="number"
                  value={courseForm.price}
                  onChange={(e) => setCourseForm(prev => ({ ...prev, price: parseFloat(e.target.value) }))}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  fullWidth
                  label="Duration (hours)"
                  type="number"
                  value={courseForm.duration}
                  onChange={(e) => setCourseForm(prev => ({ ...prev, duration: parseInt(e.target.value) }))}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Short Description"
                  value={courseForm.shortDescription}
                  onChange={(e) => setCourseForm(prev => ({ ...prev, shortDescription: e.target.value }))}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Description"
                  multiline
                  rows={4}
                  value={courseForm.description}
                  onChange={(e) => setCourseForm(prev => ({ ...prev, description: e.target.value }))}
                />
              </Grid>
            </Grid>
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCourseDialogOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleCreateCourse} disabled={loading}>
            {editingItem ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Test Dialog */}
      <Dialog open={testDialogOpen} onClose={() => setTestDialogOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle>{editingItem ? 'Edit Test' : 'Add New Test'}</DialogTitle>
        <DialogContent>
          <Box sx={{ pt: 2 }}>
            <Grid container spacing={2}>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Title"
                  value={testForm.title}
                  onChange={(e) => setTestForm(prev => ({ ...prev, title: e.target.value }))}
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <FormControl fullWidth>
                  <InputLabel>Category</InputLabel>
                  <Select
                    value={testForm.categoryId}
                    label="Category"
                    onChange={(e) => setTestForm(prev => ({ ...prev, categoryId: e.target.value }))}
                  >
                    {categories.map((category) => (
                      <MenuItem key={category.id} value={category.id}>
                        {category.name}
                      </MenuItem>
                    ))}
                  </Select>
                </FormControl>
              </Grid>
              <Grid item xs={12} sm={6}>
                <FormControl fullWidth>
                  <InputLabel>Difficulty</InputLabel>
                  <Select
                    value={testForm.difficulty}
                    label="Difficulty"
                    onChange={(e) => setTestForm(prev => ({ ...prev, difficulty: e.target.value }))}
                  >
                    <MenuItem value="EASY">Easy</MenuItem>
                    <MenuItem value="MEDIUM">Medium</MenuItem>
                    <MenuItem value="HARD">Hard</MenuItem>
                  </Select>
                </FormControl>
              </Grid>
              <Grid item xs={12} sm={4}>
                <TextField
                  fullWidth
                  label="Time Limit (minutes)"
                  type="number"
                  value={testForm.timeLimit}
                  onChange={(e) => setTestForm(prev => ({ ...prev, timeLimit: parseInt(e.target.value) }))}
                />
              </Grid>
              <Grid item xs={12} sm={4}>
                <TextField
                  fullWidth
                  label="Total Marks"
                  type="number"
                  value={testForm.totalMarks}
                  onChange={(e) => setTestForm(prev => ({ ...prev, totalMarks: parseInt(e.target.value) }))}
                />
              </Grid>
              <Grid item xs={12} sm={4}>
                <TextField
                  fullWidth
                  label="Passing Marks"
                  type="number"
                  value={testForm.passingMarks}
                  onChange={(e) => setTestForm(prev => ({ ...prev, passingMarks: parseInt(e.target.value) }))}
                />
              </Grid>
              <Grid item xs={12}>
                <TextField
                  fullWidth
                  label="Description"
                  multiline
                  rows={4}
                  value={testForm.description}
                  onChange={(e) => setTestForm(prev => ({ ...prev, description: e.target.value }))}
                />
              </Grid>
            </Grid>
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setTestDialogOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleCreateTest} disabled={loading}>
            {editingItem ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Category Dialog */}
      <Dialog open={categoryDialogOpen} onClose={() => setCategoryDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>{editingItem ? 'Edit Category' : 'Add New Category'}</DialogTitle>
        <DialogContent>
          <Box sx={{ pt: 2 }}>
            <TextField
              fullWidth
              label="Name"
              value={categoryForm.name}
              onChange={(e) => setCategoryForm(prev => ({ ...prev, name: e.target.value }))}
              sx={{ mb: 2 }}
            />
            <TextField
              fullWidth
              label="Description"
              multiline
              rows={3}
              value={categoryForm.description}
              onChange={(e) => setCategoryForm(prev => ({ ...prev, description: e.target.value }))}
              sx={{ mb: 2 }}
            />
            <TextField
              fullWidth
              label="Icon"
              value={categoryForm.icon}
              onChange={(e) => setCategoryForm(prev => ({ ...prev, icon: e.target.value }))}
              placeholder="e.g., school, code, science"
            />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCategoryDialogOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleCreateCategory} disabled={loading}>
            {editingItem ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default AdminPanel;