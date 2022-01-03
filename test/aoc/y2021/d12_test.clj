(ns aoc.y2021.d12-test
  (:require [aoc.util :as u]
            [aoc.y2021.d12 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-1 (u/input 2021 12 "example1"))
(def example-2 (u/input 2021 12 "example2"))
(def example-3 (u/input 2021 12 "example3"))

(def input (u/input 2021 12))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    10 example-1
    19 example-2
    226 example-3
    4338 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    36 example-1
    103 example-2
    3509 example-3
    114189 input))
