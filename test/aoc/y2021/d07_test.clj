(ns aoc.y2021.d07-test
  (:require [aoc.y2021.d07 :refer [parse-input part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input "16,1,2,0,4,2,7,1,2,14")

(def input (data/input 2021 7))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    37 example-input
    347449 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    168 example-input
    98039527 input))
