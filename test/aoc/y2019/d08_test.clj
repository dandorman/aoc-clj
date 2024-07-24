(ns aoc.y2019.d08-test
  (:require [aoc.util :as u]
            [aoc.y2019.d08 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example2-input (u/input 2019 8 "example2"))

(def input (u/input 2019 8))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      input 2760))

(deftest part-2-test
  (are [input output opts] (= output (part-2 input opts))
                           example2-input [[0 1] [1 0]] {:height 2 :width 2}
                           input [[0 1 1 0 0 0 1 1 0 0 1 0 0 1 0 1 1 1 1 0 1 1 1 0 0]
                                  [1 0 0 1 0 1 0 0 1 0 1 0 0 1 0 1 0 0 0 0 1 0 0 1 0]
                                  [1 0 0 1 0 1 0 0 0 0 1 0 0 1 0 1 1 1 0 0 1 1 1 0 0]
                                  [1 1 1 1 0 1 0 1 1 0 1 0 0 1 0 1 0 0 0 0 1 0 0 1 0]
                                  [1 0 0 1 0 1 0 0 1 0 1 0 0 1 0 1 0 0 0 0 1 0 0 1 0]
                                  [1 0 0 1 0 0 1 1 1 0 0 1 1 0 0 1 1 1 1 0 1 1 1 0 0]]
                                 {:height 6 :width 25}))
