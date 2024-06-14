(ns aoc.y2019.d01-test
  (:require [aoc.util :as u]
            [aoc.y2019.d01 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def input (u/input 2019 1))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      input 3367126))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      input 5047796))
