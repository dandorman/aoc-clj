(ns aoc.y2021.d22-test
  (:require [aoc.util :as u]
            [aoc.y2021.d22 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example1 (u/input 2021 22 "example1"))
(def example2 (u/input 2021 22 "example2"))
(def example3 (u/input 2021 22 "example3"))

(def input (u/input 2021 22))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    39 example1
    590784 example2
    546724 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    2758514936282235 example3
    1346544039176841 input))
