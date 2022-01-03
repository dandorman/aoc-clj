(ns aoc.y2021.d01-test
  (:require [aoc.util :as u]
            [aoc.y2021.d01 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 1 "example"))

(def input (u/input 2021 1))

(deftest part-1-test
  (are [number depths] (= number (part-1 depths))
       7 example-input
       1688 input))

(deftest part-2-test
  (are [number depths] (= number (part-2 depths))
       5 example-input
       1728 input))
