(ns aoc.y2020.d01-test
  (:require [aoc.y2020.d01 :as day-01]
            [aoc.y2020.test-utils :refer [string-reader]]
            [clojure.java.io :as io]
            [clojure.test :refer [deftest is testing]]))

(deftest part-1-test
  (testing "sample input"
    (let [input "1721\n979\n366\n299\n675\n1456\n"
          reader (-> input string-reader io/reader)]
      (is (= 514579 (day-01/part-1 reader)))))
  (testing "input"
    (let [reader (-> "2020/day-01.txt" io/resource io/reader)]
      (is (= 651651 (day-01/part-1 reader))))))

(deftest part-2-test
  (testing "sample input"
    (let [input "1721\n979\n366\n299\n675\n1456\n"
          reader (-> input string-reader io/reader)]
      (is (= 241861950 (day-01/part-2 reader)))))
  (testing "input"
    (let [reader (-> "2020/day-01.txt" io/resource io/reader)]
      (is (= 214486272 (day-01/part-2 reader))))))
