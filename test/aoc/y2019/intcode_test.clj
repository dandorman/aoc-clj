(ns aoc.y2019.intcode-test
  (:require [aoc.y2019.intcode :as intcode]
            [clojure.test :refer :all]))

(deftest output-test
  (testing "Using position mode, consider whether the input is equal to 8; output 1 (if it is) or 0 (if it is not)"
    (let [program [3 9 8 9 10 9 4 9 99 -1 8]]
      (are [input output] (= output (intcode/output program :input input))
                          8 1
                          2 0
                          17 0)))
  (testing "Using position mode, consider whether the input is less than 8; output 1 (if it is) or 0 (if it is not)"
    (let [program [3 9 7 9 10 9 4 9 99 -1 8]]
      (are [input output] (= output (intcode/output program :input input))
                          5 1
                          8 0
                          17 0)))
  (testing "Using immediate mode, consider whether the input is equal to 8; output 1 (if it is) or 0 (if it is not)"
    (let [program [3 3 1108 -1 8 3 4 3 99]]
      (are [input output] (= output (intcode/output program :input input))
                          8 1
                          4 0
                          17 0)))
  (testing "Using immediate mode, consider whether the input is less than 8; output 1 (if it is) or 0 (if it is not)"
    (let [program [3 3 1107 -1 8 3 4 3 99]]
      (are [input output] (= output (intcode/output program :input input))
                          3 1
                          8 0
                          17 0)))
  (testing "Here are some jump tests that take an input, then output 0 if the input was zero or 1 if the input was non-zero"
    (testing "using position mode"
      (let [program [3 12 6 12 15 1 13 14 13 4 13 99 -1 0 1 9]]
        (are [input output] (= output (intcode/output program :input input))
                            0 0
                            4 1)))
    (testing "using immediate mode"
      (let [program [3 3 1105 -1 9 1101 0 0 12 4 12 99 1]]
        (are [input output] (= output (intcode/output program :input input))
                            0 0
                            4 1))))
  (testing "The program will then output 999 if the input value is below 8, output 1000 if the input value is equal to 8, or output 1001 if the input value is greater than 8"
    (let [program [3 21 1008 21 8 20 1005 20 22 107 8 21 20 1006 20 31
                   1106 0 36 98 0 0 1002 21 125 20 4 20 1105 1 46 104
                   999 1105 1 46 1101 1000 1 20 4 20 1105 1 46 98 99]]
      (are [input output] (= output (intcode/output program :input input))
                          7 999
                          8 1000
                          9 1001))))

(deftest relative-mode-parameters-test
  (is (= (intcode/accumulate-output [109 1 204 -1 1001 100 1 100 1008 100 16 101 1006 101 0 99])
         [109 1 204 -1 1001 100 1 100 1008 100 16 101 1006 101 0 99])))

(deftest large-numbers-test
  (is (= 16 (count (str (intcode/output [1102 34915192 34915192 7 4 7 99 0])))))
  (is (= 1125899906842624 (intcode/output [104 1125899906842624 99]))))

