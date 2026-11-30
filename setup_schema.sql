-- Populate 10 unique top LeetCode problems with rich descriptions, examples, constraints and multiple test cases

DELETE FROM test_cases;
ALTER TABLE test_cases AUTO_INCREMENT = 1;

DELETE FROM problems;
ALTER TABLE problems AUTO_INCREMENT = 1;

-- 1. Two Sum
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
1, 'Two Sum', 'LeetCode', 'Easy', 'Arrays & Hashing',
'<h3>Description</h3>
<p>Given an array of integers <code>nums</code> and an integer <code>target</code>, return <em>indices of the two numbers such that they add up to <code>target</code></em>.</p>
<p>You may assume that each input would have <strong>exactly one solution</strong>, and you may not use the same element twice. You can return the answer in any order.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> nums = [2,7,11,15], target = 9
<strong>Output:</strong> 0 1
<strong>Explanation:</strong> Because nums[0] + nums[1] == 9, we return 0 1.</pre>
</div>

<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> nums = [3,2,4], target = 6
<strong>Output:</strong> 1 2</pre>
</div>

<h3>Constraints</h3>
<ul>
  <li><code>2 &le; nums.length &le; 10<sup>4</sup></code></li>
  <li><code>-10<sup>9</sup> &le; nums[i] &le; 10<sup>9</sup></code></li>
  <li><code>-10<sup>9</sup> &le; target &le; 10<sup>9</sup></code></li>
  <li><strong>Only one valid answer exists.</strong></li>
</ul>'
);

-- 2. Reverse String
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
2, 'Reverse String', 'LeetCode', 'Easy', 'Two Pointers',
'<h3>Description</h3>
<p>Write a function that reverses a string. The input string is given as an array of characters.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> hello
<strong>Output:</strong> olleh</pre>
</div>
<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> Hannah
<strong>Output:</strong> hannaH</pre>
</div>

<h3>Constraints</h3>
<ul>
  <li><code>1 &le; s.length &le; 10<sup>5</sup></code></li>
  <li><code>s</code> consists of printable ASCII characters.</li>
</ul>'
);

-- 3. Valid Palindrome
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
3, 'Valid Palindrome', 'LeetCode', 'Easy', 'Two Pointers',
'<h3>Description</h3>
<p>A phrase is a <strong>palindrome</strong> if, after converting all uppercase letters into lowercase letters and removing all non-alphanumeric characters, it reads the same forward and backward.</p>
<p>Print <code>true</code> if it is a palindrome, or <code>false</code> otherwise.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> A man, a plan, a canal: Panama
<strong>Output:</strong> true</pre>
</div>
<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> race a car
<strong>Output:</strong> false</pre>
</div>'
);

-- 4. Maximum Subarray (Kadane)
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
4, 'Maximum Subarray', 'LeetCode', 'Medium', 'Dynamic Programming',
'<h3>Description</h3>
<p>Given an integer array <code>nums</code>, find the subarray with the largest sum, and return <em>its sum</em>.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> 9\n-2 1 -3 4 -1 2 1 -5 4
<strong>Output:</strong> 6
<strong>Explanation:</strong> The subarray [4,-1,2,1] has the largest sum 6.</pre>
</div>
<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> 5\n5 4 -1 7 8
<strong>Output:</strong> 23</pre>
</div>'
);

-- 5. Binary Search
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
5, 'Binary Search', 'LeetCode', 'Easy', 'Binary Search',
'<h3>Description</h3>
<p>Given an array of integers <code>nums</code> which is sorted in ascending order, and an integer <code>target</code>, write a function to search <code>target</code> in <code>nums</code>. If <code>target</code> exists, return its index. Otherwise, return <code>-1</code>.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> 6\n-1 0 3 5 9 12\n9
<strong>Output:</strong> 4</pre>
</div>
<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> 6\n-1 0 3 5 9 12\n2
<strong>Output:</strong> -1</pre>
</div>'
);

-- 6. Contains Duplicate
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
6, 'Contains Duplicate', 'LeetCode', 'Easy', 'Arrays & Hashing',
'<h3>Description</h3>
<p>Given an integer array <code>nums</code>, return <code>true</code> if any value appears <strong>at least twice</strong> in the array, and return <code>false</code> if every element is distinct.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> 4\n1 2 3 1
<strong>Output:</strong> true</pre>
</div>
<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> 4\n1 2 3 4
<strong>Output:</strong> false</pre>
</div>'
);

-- 7. Best Time to Buy and Sell Stock
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
7, 'Best Time to Buy and Sell Stock', 'LeetCode', 'Easy', 'Dynamic Programming',
'<h3>Description</h3>
<p>You are given an array <code>prices</code> where <code>prices[i]</code> is the price of a given stock on the <code>i<sup>th</sup></code> day.</p>
<p>You want to maximize your profit by choosing a <strong>single day</strong> to buy one stock and choosing a <strong>different day in the future</strong> to sell that stock.</p>
<p>Return the maximum profit you can achieve from this transaction. If you cannot achieve any profit, return <code>0</code>.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> 6\n7 1 5 3 6 4
<strong>Output:</strong> 5
<strong>Explanation:</strong> Buy on day 2 (price = 1) and sell on day 5 (price = 6), profit = 6-1 = 5.</pre>
</div>
<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> 5\n7 6 4 3 1
<strong>Output:</strong> 0</pre>
</div>'
);

-- 8. Valid Anagram
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
8, 'Valid Anagram', 'LeetCode', 'Easy', 'Strings & Hashing',
'<h3>Description</h3>
<p>Given two strings <code>s</code> and <code>t</code>, return <code>true</code> if <code>t</code> is an anagram of <code>s</code>, and <code>false</code> otherwise.</p>
<p>An Anagram is a word formed by rearranging the letters of a different word, typically using all the original letters exactly once.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> anagram\nnagaram
<strong>Output:</strong> true</pre>
</div>
<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> rat\ncar
<strong>Output:</strong> false</pre>
</div>'
);

-- 9. Climbing Stairs
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
9, 'Climbing Stairs', 'LeetCode', 'Easy', 'Dynamic Programming',
'<h3>Description</h3>
<p>You are climbing a staircase. It takes <code>n</code> steps to reach the top.</p>
<p>Each time you can either climb <code>1</code> or <code>2</code> steps. In how many distinct ways can you climb to the top?</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> 2
<strong>Output:</strong> 2</pre>
</div>
<div class="example-box">
<p><strong>Example 2:</strong></p>
<pre><strong>Input:</strong> 3
<strong>Output:</strong> 3</pre>
</div>'
);

-- 10. Invert Binary Tree
INSERT INTO problems (id, title, source, difficulty, topic, description) VALUES (
10, 'Find Peak Element', 'LeetCode', 'Medium', 'Binary Search',
'<h3>Description</h3>
<p>A peak element is an element that is strictly greater than its neighbors.</p>
<p>Given a 0-indexed integer array <code>nums</code>, find a peak element, and return its index. If the array contains multiple peaks, return the index to <strong>any of the peaks</strong>.</p>
<p>You must write an algorithm that runs in <code>O(log n)</code> time.</p>

<h3>Examples</h3>
<div class="example-box">
<p><strong>Example 1:</strong></p>
<pre><strong>Input:</strong> 4\n1 2 3 1
<strong>Output:</strong> 2
<strong>Explanation:</strong> 3 is a peak element and your function should return the index number 2.</pre>
</div>'
);

-- Insert 3+ Test cases for each of the 10 problems
-- 1. Two Sum
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES 
(1, 1, '4\n2 7 11 15\n9', '0 1'),
(1, 2, '3\n3 2 4\n6', '1 2'),
(1, 3, '2\n3 3\n6', '0 1');

-- 2. Reverse String
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(2, 1, 'hello', 'olleh'),
(2, 2, 'Hannah', 'hannaH'),
(2, 3, 'coding', 'gnidoc');

-- 3. Valid Palindrome
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(3, 1, 'A man, a plan, a canal: Panama', 'true'),
(3, 2, 'race a car', 'false'),
(3, 3, 'abcba', 'true');

-- 4. Maximum Subarray
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(4, 1, '9\n-2 1 -3 4 -1 2 1 -5 4', '6'),
(4, 2, '1\n1', '1'),
(4, 3, '5\n5 4 -1 7 8', '23');

-- 5. Binary Search
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(5, 1, '6\n-1 0 3 5 9 12\n9', '4'),
(5, 2, '6\n-1 0 3 5 9 12\n2', '-1'),
(5, 3, '1\n5\n5', '0');

-- 6. Contains Duplicate
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(6, 1, '4\n1 2 3 1', 'true'),
(6, 2, '4\n1 2 3 4', 'false'),
(6, 3, '10\n1 1 1 3 3 4 3 2 4 2', 'true');

-- 7. Buy and Sell Stock
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(7, 1, '6\n7 1 5 3 6 4', '5'),
(7, 2, '5\n7 6 4 3 1', '0'),
(7, 3, '6\n2 4 1 5 7 2', '6');

-- 8. Valid Anagram
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(8, 1, 'anagram\nnagaram', 'true'),
(8, 2, 'rat\ncar', 'false'),
(8, 3, 'listen\nsilent', 'true');

-- 9. Climbing Stairs
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(9, 1, '2', '2'),
(9, 2, '3', '3'),
(9, 3, '5', '8');

-- 10. Find Peak Element
INSERT INTO test_cases (problem_id, test_number, input_data, expected_output) VALUES
(10, 1, '4\n1 2 3 1', '2'),
(10, 2, '1\n10', '0'),
(10, 3, '7\n1 2 1 3 5 6 4', '5');
