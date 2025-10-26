import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Container,
  Typography,
  Paper,
  Box,
  Button,
  Radio,
  RadioGroup,
  FormControlLabel,
  FormControl,
  LinearProgress,
  Alert,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Chip,
  Card,
  CardContent,
  CircularProgress,
} from '@mui/material';
import {
  Timer as TimerIcon,
  NavigateNext as NextIcon,
  NavigateBefore as PrevIcon,
  Flag as FlagIcon,
  CheckCircle as SubmitIcon,
  CheckCircle,
} from '@mui/icons-material';
import { useAuth } from '../../contexts/AuthContext';
import api from '../../services/api';

const TakeTest = () => {
  const { testId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [test, setTest] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [answers, setAnswers] = useState({});
  const [timeRemaining, setTimeRemaining] = useState(null);
  const [testStarted, setTestStarted] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [submitDialogOpen, setSubmitDialogOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [testResult, setTestResult] = useState(null);

  useEffect(() => {
    fetchTestDetails();
  }, [testId]);

  useEffect(() => {
    let timer;
    if (testStarted && timeRemaining > 0) {
      timer = setInterval(() => {
        setTimeRemaining(prev => {
          if (prev <= 1) {
            handleAutoSubmit();
            return 0;
          }
          return prev - 1;
        });
      }, 1000);
    }
    return () => clearInterval(timer);
  }, [testStarted, timeRemaining]);

  const fetchTestDetails = async () => {
    try {
      setLoading(true);
      const [testResponse, questionsResponse] = await Promise.all([
        api.get(`/tests/${testId}`),
        api.get(`/tests/${testId}/questions`)
      ]);
      
      setTest(testResponse.data);
      setQuestions(questionsResponse.data);
      
      // Set time limit if available
      if (testResponse.data.timeLimit) {
        setTimeRemaining(testResponse.data.timeLimit * 60); // Convert minutes to seconds
      }
    } catch (error) {
      setError('Failed to load test. Please try again.');
      console.error('Error fetching test:', error);
    } finally {
      setLoading(false);
    }
  };

  const startTest = async () => {
    try {
      // Start the test session on the backend
      await api.post(`/test-results/start/${testId}`);
      setTestStarted(true);
    } catch (error) {
      setError('Failed to start test. Please try again.');
      console.error('Error starting test:', error);
    }
  };

  const handleAnswerChange = (questionId, selectedOption) => {
    setAnswers(prev => ({
      ...prev,
      [questionId]: {
        questionId,
        selectedOption,
        timeSpent: 30 // This would be calculated based on actual time spent
      }
    }));
  };

  const handleNextQuestion = () => {
    if (currentQuestionIndex < questions.length - 1) {
      setCurrentQuestionIndex(prev => prev + 1);
    }
  };

  const handlePreviousQuestion = () => {
    if (currentQuestionIndex > 0) {
      setCurrentQuestionIndex(prev => prev - 1);
    }
  };

  const handleAutoSubmit = async () => {
    await submitTest(true);
  };

  const submitTest = async (autoSubmit = false) => {
    try {
      setSubmitting(true);
      
      // Prepare answers array
      const answersArray = Object.values(answers);
      
      const response = await api.post(`/test-results/submit/${testId}`, {
        answers: answersArray,
        autoSubmitted: autoSubmit
      });
      
      setTestResult(response.data);
      setSubmitDialogOpen(false);
      
      // Redirect to results page after a short delay
      setTimeout(() => {
        navigate(`/test-results/${response.data.id}`);
      }, 2000);
      
    } catch (error) {
      setError('Failed to submit test. Please try again.');
      console.error('Error submitting test:', error);
    } finally {
      setSubmitting(false);
    }
  };

  const formatTime = (seconds) => {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const secs = seconds % 60;
    
    if (hours > 0) {
      return `${hours}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
    }
    return `${minutes}:${secs.toString().padStart(2, '0')}`;
  };

  const getProgressPercentage = () => {
    const answeredQuestions = Object.keys(answers).length;
    return (answeredQuestions / questions.length) * 100;
  };

  const currentQuestion = questions[currentQuestionIndex];

  if (loading) {
    return (
      <Container maxWidth="md" sx={{ mt: 4, display: 'flex', justifyContent: 'center' }}>
        <CircularProgress size={60} />
      </Container>
    );
  }

  if (error) {
    return (
      <Container maxWidth="md" sx={{ mt: 4 }}>
        <Alert severity="error">{error}</Alert>
      </Container>
    );
  }

  if (!testStarted) {
    return (
      <Container maxWidth="md" sx={{ mt: 4 }}>
        <Paper elevation={3} sx={{ p: 4 }}>
          <Typography variant="h4" gutterBottom>
            {test?.title}
          </Typography>
          
          <Typography variant="body1" paragraph>
            {test?.description}
          </Typography>

          <Box sx={{ mb: 3 }}>
            <Typography variant="h6" gutterBottom>Test Information:</Typography>
            <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2 }}>
              <Typography>Questions: {questions.length}</Typography>
              <Typography>Time Limit: {test?.timeLimit ? `${test.timeLimit} minutes` : 'No limit'}</Typography>
              <Typography>Total Marks: {test?.totalMarks || 'N/A'}</Typography>
              <Typography>Passing Marks: {test?.passingMarks || 'N/A'}</Typography>
            </Box>
          </Box>

          <Alert severity="info" sx={{ mb: 3 }}>
            <Typography variant="body2">
              • Read each question carefully before answering<br/>
              • You can navigate between questions using the navigation buttons<br/>
              • Your answers are saved automatically<br/>
              • Click "Submit Test" when you're finished
            </Typography>
          </Alert>

          <Button
            variant="contained"
            size="large"
            onClick={startTest}
            fullWidth
            sx={{ mt: 2 }}
          >
            Start Test
          </Button>
        </Paper>
      </Container>
    );
  }

  if (testResult) {
    return (
      <Container maxWidth="md" sx={{ mt: 4 }}>
        <Paper elevation={3} sx={{ p: 4, textAlign: 'center' }}>
          <CheckCircle sx={{ fontSize: 64, color: 'success.main', mb: 2 }} />
          <Typography variant="h4" gutterBottom>
            Test Submitted Successfully!
          </Typography>
          <Typography variant="body1" paragraph>
            Your test has been submitted and is being processed.
          </Typography>
          <Typography variant="body2">
            Redirecting to results page...
          </Typography>
        </Paper>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ mt: 2, mb: 4 }}>
      {/* Header with timer and progress */}
      <Paper elevation={2} sx={{ p: 2, mb: 3 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
          <Typography variant="h6">{test?.title}</Typography>
          {timeRemaining !== null && (
            <Box sx={{ display: 'flex', alignItems: 'center' }}>
              <TimerIcon sx={{ mr: 1 }} />
              <Chip 
                label={formatTime(timeRemaining)} 
                color={timeRemaining < 300 ? 'error' : 'primary'}
                variant="outlined"
              />
            </Box>
          )}
        </Box>
        
        <Box sx={{ mb: 1 }}>
          <Typography variant="body2" color="text.secondary">
            Progress: {Object.keys(answers).length} of {questions.length} questions answered
          </Typography>
        </Box>
        <LinearProgress 
          variant="determinate" 
          value={getProgressPercentage()} 
          sx={{ height: 8, borderRadius: 4 }}
        />
      </Paper>

      <Box sx={{ display: 'flex', gap: 3 }}>
        {/* Question Panel */}
        <Paper elevation={3} sx={{ flex: 1, p: 3 }}>
          {currentQuestion && (
            <>
              <Box sx={{ mb: 3 }}>
                <Typography variant="h6" gutterBottom>
                  Question {currentQuestionIndex + 1} of {questions.length}
                </Typography>
                <Typography variant="body1" paragraph>
                  {currentQuestion.questionText}
                </Typography>
              </Box>

              <FormControl component="fieldset" sx={{ width: '100%' }}>
                <RadioGroup
                  value={answers[currentQuestion.id]?.selectedOption || ''}
                  onChange={(e) => handleAnswerChange(currentQuestion.id, e.target.value)}
                >
                  {currentQuestion.options?.map((option, index) => (
                    <FormControlLabel
                      key={index}
                      value={option}
                      control={<Radio />}
                      label={option}
                      sx={{ mb: 1 }}
                    />
                  ))}
                </RadioGroup>
              </FormControl>

              {/* Navigation Buttons */}
              <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 4 }}>
                <Button
                  startIcon={<PrevIcon />}
                  onClick={handlePreviousQuestion}
                  disabled={currentQuestionIndex === 0}
                >
                  Previous
                </Button>
                
                <Button
                  endIcon={<NextIcon />}
                  onClick={handleNextQuestion}
                  disabled={currentQuestionIndex === questions.length - 1}
                >
                  Next
                </Button>
              </Box>
            </>
          )}
        </Paper>

        {/* Question Navigator */}
        <Card sx={{ width: 250 }}>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Questions
            </Typography>
            
            <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: 1, mb: 3 }}>
              {questions.map((question, index) => (
                <Button
                  key={question.id}
                  variant={currentQuestionIndex === index ? "contained" : "outlined"}
                  size="small"
                  onClick={() => setCurrentQuestionIndex(index)}
                  sx={{ 
                    minWidth: 32, 
                    height: 32,
                    backgroundColor: answers[question.id] ? 
                      (currentQuestionIndex === index ? undefined : 'success.light') : 
                      undefined
                  }}
                >
                  {index + 1}
                </Button>
              ))}
            </Box>

            <Button
              variant="contained"
              color="success"
              fullWidth
              startIcon={<FlagIcon />}
              onClick={() => setSubmitDialogOpen(true)}
              sx={{ mt: 2 }}
            >
              Submit Test
            </Button>
          </CardContent>
        </Card>
      </Box>

      {/* Submit Confirmation Dialog */}
      <Dialog open={submitDialogOpen} onClose={() => setSubmitDialogOpen(false)}>
        <DialogTitle>Submit Test</DialogTitle>
        <DialogContent>
          <Typography gutterBottom>
            Are you sure you want to submit your test?
          </Typography>
          <Typography variant="body2" color="text.secondary">
            You have answered {Object.keys(answers).length} out of {questions.length} questions.
            {Object.keys(answers).length < questions.length && (
              " Unanswered questions will be marked as incorrect."
            )}
          </Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setSubmitDialogOpen(false)}>
            Continue Test
          </Button>
          <Button 
            variant="contained" 
            onClick={() => submitTest()}
            disabled={submitting}
            startIcon={submitting ? <CircularProgress size={16} /> : <SubmitIcon />}
          >
            Submit Test
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default TakeTest;